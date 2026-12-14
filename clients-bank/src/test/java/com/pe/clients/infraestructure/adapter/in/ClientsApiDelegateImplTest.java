package com.pe.clients.infraestructure.adapter.in;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.pe.clients.api.dto.ClientRequest;
import com.pe.clients.application.exception.AppException;
import com.pe.clients.application.service.ClientService;
import com.pe.clients.domain.model.Client;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ClientsApiDelegateImplTest {

  @Mock
  private ClientService clientService;

  @InjectMocks
  private ClientsApiDelegateImpl clientsApiDelegate;

  private Client buildClient() {
    return Client.builder()
        .id("1")
        .typeClient("P")
        .numberDocument("12345678")
        .name("Juan Perez")
        .email("juan@mail.com")
        .phone("999888777")
        .build();
  }

  @Test
  void getClientByNumberDocumentReturnsOk() {
    when(clientService.findByNumberDocument("12345678")).thenReturn(Mono.just(buildClient()));

    StepVerifier.create(clientsApiDelegate.getClientByNumberDocument("12345678", null))
        .assertNext(response -> {
          assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
          assertThat(response.getBody()).isNotNull();
          assertThat(response.getBody().getNumberDocument()).isEqualTo("12345678");
          assertThat(response.getBody().getDscTypeClient()).isEqualTo("PERSONAL");
        })
        .verifyComplete();
  }

  @Test
  void getClientByNumberDocumentReturnsNotFound() {
    when(clientService.findByNumberDocument("00000000")).thenReturn(Mono.empty());

    StepVerifier.create(clientsApiDelegate.getClientByNumberDocument("00000000", null))
        .assertNext(response ->
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND))
        .verifyComplete();
  }

  @Test
  void createClientReturnsOkWithMessage() {
    ClientRequest request = ClientRequest.builder()
        .typeClient("P")
        .numberDocument("12345678")
        .name("Juan Perez")
        .build();
    when(clientService.create(any(Client.class))).thenReturn(Mono.just("creado"));

    StepVerifier.create(clientsApiDelegate.createClient(Mono.just(request), null))
        .assertNext(response -> {
          assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
          assertThat(response.getBody()).isNotNull();
          assertThat(response.getBody().getMessage()).isEqualTo("creado");
        })
        .verifyComplete();
  }

  @Test
  void createClientPropagatesServiceError() {
    ClientRequest request = ClientRequest.builder()
        .typeClient("P")
        .numberDocument("12345678")
        .build();
    when(clientService.create(any(Client.class)))
        .thenReturn(Mono.error(new AppException("cliente ya registrado")));

    StepVerifier.create(clientsApiDelegate.createClient(Mono.just(request), null))
        .expectError(AppException.class)
        .verify();
  }

  @Test
  void getClientsReturnsOkWithClients() {
    when(clientService.findAll()).thenReturn(Flux.just(buildClient(), buildClient()));

    StepVerifier.create(clientsApiDelegate.getClients(null))
        .assertNext(response -> {
          assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
          StepVerifier.create(response.getBody())
              .expectNextCount(2)
              .verifyComplete();
        })
        .verifyComplete();
  }

}

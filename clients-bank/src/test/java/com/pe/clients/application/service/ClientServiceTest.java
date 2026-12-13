package com.pe.clients.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pe.clients.application.exception.AppException;
import com.pe.clients.domain.exception.ModelException;
import com.pe.clients.domain.model.Client;
import com.pe.clients.domain.port.out.ClientRepositoryOutPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

  @Mock
  private ClientRepositoryOutPort clientRepositoryOutPort;

  @InjectMocks
  private ClientService clientService;

  private Client buildClient(String typeClient) {
    return Client.builder()
        .typeClient(typeClient)
        .numberDocument("12345678")
        .name("Juan Perez")
        .email("juan@mail.com")
        .phone("999888777")
        .build();
  }

  @Test
  void findAllReturnsAllClients() {
    Client client = buildClient("P");
    when(clientRepositoryOutPort.findAll()).thenReturn(Flux.just(client, client));

    StepVerifier.create(clientService.findAll())
        .expectNextCount(2)
        .verifyComplete();
  }

  @Test
  void findByNumberDocumentReturnsClient() {
    Client client = buildClient("P");
    when(clientRepositoryOutPort.findByNumberDocument("12345678")).thenReturn(Mono.just(client));

    StepVerifier.create(clientService.findByNumberDocument("12345678"))
        .expectNext(client)
        .verifyComplete();
  }

  @Test
  void createSavesClientWhenDocumentIsNotRegistered() {
    Client client = buildClient("P");
    when(clientRepositoryOutPort.findByNumberDocument("12345678")).thenReturn(Mono.empty());
    when(clientRepositoryOutPort.save(client)).thenReturn(Mono.just(client));

    StepVerifier.create(clientService.create(client))
        .expectNext("El cliente cuyo número de documento es 12345678 ha sido creado correctamente")
        .verifyComplete();
  }

  @Test
  void createFailsWhenDocumentIsAlreadyRegistered() {
    Client client = buildClient("P");
    when(clientRepositoryOutPort.findByNumberDocument("12345678")).thenReturn(Mono.just(client));

    StepVerifier.create(clientService.create(client))
        .expectErrorSatisfies(error -> assertThat(error)
            .isInstanceOf(AppException.class)
            .hasMessage("El número de documento ya está registrado"))
        .verify();
    verify(clientRepositoryOutPort, never()).save(any());
  }

  @Test
  void createFailsWhenTypeClientIsInvalid() {
    Client client = buildClient("X");

    StepVerifier.create(clientService.create(client))
        .expectError(ModelException.class)
        .verify();
    verify(clientRepositoryOutPort, never()).findByNumberDocument(any());
    verify(clientRepositoryOutPort, never()).save(any());
  }

}

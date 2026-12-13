package com.pe.clients.infraestructure.adapter.out;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.pe.clients.domain.enums.TypeClientEnum;
import com.pe.clients.domain.model.Client;
import com.pe.clients.infraestructure.persistence.document.ClientDocument;
import com.pe.clients.infraestructure.persistence.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ClientRepositoryAdapterTest {

  @Mock
  private ClientRepository clientRepository;

  @InjectMocks
  private ClientRepositoryAdapter clientRepositoryAdapter;

  private ClientDocument buildDocument() {
    return ClientDocument.builder()
        .id("1")
        .typeClient(TypeClientEnum.P)
        .numberDocument("12345678")
        .name("Juan Perez")
        .email("juan@mail.com")
        .phone("999888777")
        .build();
  }

  @Test
  void findAllMapsDocumentsToClients() {
    when(clientRepository.findAll()).thenReturn(Flux.just(buildDocument()));

    StepVerifier.create(clientRepositoryAdapter.findAll())
        .assertNext(client -> {
          assertThat(client.getId()).isEqualTo("1");
          assertThat(client.getDscTypeClient()).isEqualTo("PERSONAL");
        })
        .verifyComplete();
  }

  @Test
  void saveConvertsAndPersistsClient() {
    Client client = Client.builder()
        .typeClient("P")
        .numberDocument("12345678")
        .name("Juan Perez")
        .build();
    when(clientRepository.save(any(ClientDocument.class))).thenReturn(Mono.just(buildDocument()));

    StepVerifier.create(clientRepositoryAdapter.save(client))
        .assertNext(saved -> {
          assertThat(saved.getId()).isEqualTo("1");
          assertThat(saved.getNumberDocument()).isEqualTo("12345678");
        })
        .verifyComplete();
  }

  @Test
  void findByNumberDocumentReturnsClient() {
    when(clientRepository.findByNumberDocument("12345678")).thenReturn(Mono.just(buildDocument()));

    StepVerifier.create(clientRepositoryAdapter.findByNumberDocument("12345678"))
        .assertNext(client -> assertThat(client.getNumberDocument()).isEqualTo("12345678"))
        .verifyComplete();
  }

  @Test
  void findByNumberDocumentReturnsEmptyWhenNotFound() {
    when(clientRepository.findByNumberDocument("00000000")).thenReturn(Mono.empty());

    StepVerifier.create(clientRepositoryAdapter.findByNumberDocument("00000000"))
        .verifyComplete();
  }

}

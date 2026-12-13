package com.pe.clients.infraestructure.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.pe.clients.api.dto.ClientRequest;
import com.pe.clients.api.dto.ClientResponse;
import com.pe.clients.domain.enums.TypeClientEnum;
import com.pe.clients.domain.model.Client;
import com.pe.clients.infraestructure.persistence.document.ClientDocument;
import org.junit.jupiter.api.Test;

class ClientMapperTest {

  @Test
  void documentToClientMapsAllFields() {
    ClientDocument document = ClientDocument.builder()
        .id("1")
        .typeClient(TypeClientEnum.E)
        .numberDocument("20123456789")
        .name("Empresa SAC")
        .email("empresa@mail.com")
        .phone("014445555")
        .build();

    Client client = ClientMapper.documentToClient(document);

    assertThat(client.getId()).isEqualTo("1");
    assertThat(client.getTypeClient()).isEqualTo("E");
    assertThat(client.getDscTypeClient()).isEqualTo("EMPRESARIAL");
    assertThat(client.getNumberDocument()).isEqualTo("20123456789");
    assertThat(client.getName()).isEqualTo("Empresa SAC");
    assertThat(client.getEmail()).isEqualTo("empresa@mail.com");
    assertThat(client.getPhone()).isEqualTo("014445555");
  }

  @Test
  void clientToDocumentMapsAllFields() {
    Client client = Client.builder()
        .typeClient("V")
        .numberDocument("12345678")
        .name("Juan Perez")
        .email("juan@mail.com")
        .phone("999888777")
        .build();

    ClientDocument document = ClientMapper.clientToDocument(client);

    assertThat(document.getId()).isNull();
    assertThat(document.getTypeClient()).isEqualTo(TypeClientEnum.V);
    assertThat(document.getNumberDocument()).isEqualTo("12345678");
    assertThat(document.getName()).isEqualTo("Juan Perez");
    assertThat(document.getEmail()).isEqualTo("juan@mail.com");
    assertThat(document.getPhone()).isEqualTo("999888777");
  }

  @Test
  void requestToClientMapsAllFields() {
    ClientRequest request = ClientRequest.builder()
        .typeClient("P")
        .numberDocument("12345678")
        .name("Juan Perez")
        .email("juan@mail.com")
        .phone("999888777")
        .build();

    Client client = ClientMapper.requestToClient(request);

    assertThat(client.getTypeClient()).isEqualTo("P");
    assertThat(client.getNumberDocument()).isEqualTo("12345678");
    assertThat(client.getName()).isEqualTo("Juan Perez");
    assertThat(client.getEmail()).isEqualTo("juan@mail.com");
    assertThat(client.getPhone()).isEqualTo("999888777");
  }

  @Test
  void clientToResponseMapsAllFields() {
    Client client = Client.builder()
        .id("1")
        .typeClient("PY")
        .numberDocument("20123456789")
        .name("Pyme SAC")
        .email("pyme@mail.com")
        .phone("014445555")
        .build();

    ClientResponse response = ClientMapper.clientToResponse(client);

    assertThat(response.getId()).isEqualTo("1");
    assertThat(response.getTypeClient()).isEqualTo("PY");
    assertThat(response.getDscTypeClient()).isEqualTo("PYME");
    assertThat(response.getNumberDocument()).isEqualTo("20123456789");
    assertThat(response.getName()).isEqualTo("Pyme SAC");
    assertThat(response.getEmail()).isEqualTo("pyme@mail.com");
    assertThat(response.getPhone()).isEqualTo("014445555");
  }

}

package com.pe.clients.infraestructure.adapter.in;

import com.pe.clients.api.ClientsApiDelegate;
import com.pe.clients.api.dto.ClientRequest;
import com.pe.clients.api.dto.ClientResponse;
import com.pe.clients.api.dto.MessageResponse;
import com.pe.clients.application.service.ClientService;
import com.pe.clients.domain.model.Client;
import com.pe.clients.infraestructure.mapper.ClientMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ClientsApiDelegateImpl implements ClientsApiDelegate {

  private final ClientService clientService;

  @Override
  public Mono<ResponseEntity<ClientResponse>> getClientByNumberDocument(String numberDocument,
      ServerWebExchange exchange) {
    return clientService.findByNumberDocument(numberDocument)
        .map(ClientMapper::clientToResponse)
        .map(ResponseEntity::ok)
        .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()));
  }

  @Override
  public Mono<ResponseEntity<MessageResponse>> createClient(
      Mono<ClientRequest> clientRequest,
      ServerWebExchange exchange) {
    return clientRequest.flatMap(request -> createClientInternal(request));
  }

  private Mono<ResponseEntity<MessageResponse>> createClientInternal(
      ClientRequest request) {
    Client client = ClientMapper.requestToClient(request);

    return clientService.create(client)
        .map(message -> new MessageResponse().message(message))
        .map(ResponseEntity::ok);
  }

  public Mono<ResponseEntity<Flux<ClientResponse>>> getClients(ServerWebExchange exchange) {
    return Mono.just(ResponseEntity.ok()
        .body(clientService.findAll().map(ClientMapper::clientToResponse)));
  }

}

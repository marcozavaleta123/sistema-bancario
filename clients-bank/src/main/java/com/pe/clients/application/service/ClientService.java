package com.pe.clients.application.service;

import com.pe.clients.application.exception.AppException;
import com.pe.clients.domain.enums.TypeClientEnum;
import com.pe.clients.domain.model.Client;
import com.pe.clients.domain.port.in.ClientUseCase;
import com.pe.clients.domain.port.out.ClientRepositoryOutPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ClientService implements ClientUseCase {

  private final ClientRepositoryOutPort clientRepositoryOutPort;

  @Override
  public Flux<Client> findAll() {
    return clientRepositoryOutPort.findAll();
  }

  @Override
  public Mono<String> create(Client client) {
    return Mono.fromRunnable(() -> TypeClientEnum.fromCode(client.getTypeClient()))
        .then(Mono.defer(() -> findByNumberDocument(client.getNumberDocument())))
        .flatMap(existingClient -> Mono.<Client>error(
            new AppException("El número de documento ya está registrado")))
        .switchIfEmpty(Mono.defer(() -> clientRepositoryOutPort.save(client)))
        .map(savedClient -> "El cliente cuyo número de documento es "
            + savedClient.getNumberDocument() + " ha sido creado correctamente");
  }

  @Override
  public Mono<Client> findByNumberDocument(String numberDocument) {
    return clientRepositoryOutPort.findByNumberDocument(numberDocument);
  }

}

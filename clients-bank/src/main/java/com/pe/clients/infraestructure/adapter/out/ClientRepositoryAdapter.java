package com.pe.clients.infraestructure.adapter.out;

import com.pe.clients.domain.model.Client;
import com.pe.clients.domain.port.out.ClientRepositoryOutPort;
import com.pe.clients.infraestructure.mapper.ClientMapper;
import com.pe.clients.infraestructure.persistence.document.ClientDocument;
import com.pe.clients.infraestructure.persistence.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class ClientRepositoryAdapter implements ClientRepositoryOutPort {

  private final ClientRepository clientRepository;

  @Override
  public Flux<Client> findAll() {
    return clientRepository.findAll().map(ClientMapper::documentToClient);
  }

  @Override
  public Mono<Client> save(Client client) {
    ClientDocument document = ClientMapper.clientToDocument(client);
    return clientRepository.save(document).map(ClientMapper::documentToClient);
  }

  @Override
  public Mono<Client> findByNumberDocument(String numberDocument) {
    return clientRepository.findByNumberDocument(numberDocument)
        .map(ClientMapper::documentToClient);
  }

}

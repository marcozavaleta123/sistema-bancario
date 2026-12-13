package com.pe.clients.infraestructure.persistence.repository;

import com.pe.clients.infraestructure.persistence.document.ClientDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface ClientRepository extends ReactiveMongoRepository<ClientDocument, String> {

  Mono<ClientDocument> findByNumberDocument(String numberDocument);

}

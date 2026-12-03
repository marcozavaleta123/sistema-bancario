package com.pe.clients.infraestructure.persistence.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.pe.clients.infraestructure.persistence.document.ClientDocument;

import reactor.core.publisher.Mono;

public interface ClientRepository extends ReactiveMongoRepository<ClientDocument, String> {
	
	public Mono<ClientDocument> findByNumberDocument(String numberDocument);

}

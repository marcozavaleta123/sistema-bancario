package com.pe.clients.domain.port.out;

import com.pe.clients.domain.model.Client;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClientRepositoryOutPort {
	
	Mono<Client> findByNumberDocument(String numberDocument);
	
	Mono<Client> save(Client client);
	
	Flux<Client> findAll();

}

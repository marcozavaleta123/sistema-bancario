package com.pe.clients.domain.port.in;

import com.pe.clients.domain.model.Client;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClientUseCase {
	
	Mono<String> create(Client client);
	
	Mono<Client> findByNumberDocument(String numberDocument);
	
	Flux<Client> findAll();

}

package com.pe.clients.application.service;

import org.springframework.stereotype.Service;

import com.pe.clients.domain.model.Client;
import com.pe.clients.domain.port.in.ClientUseCase;
import com.pe.clients.domain.port.out.ClientRepositoryOutPort;
import com.pe.clients.infraestructure.exception.BusinessException;

import lombok.RequiredArgsConstructor;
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
	    return 
	    		findByNumberDocument(client.getNumberDocument())
	        .flatMap(existingClient ->
	            Mono.<Client>error(new BusinessException("El número de documento ya está registrado"))
	        )
	        .switchIfEmpty(Mono.defer(() -> (!client.getTypeClient().equals("P") && !client.getTypeClient().equals("E")) ? Mono.error(new BusinessException("El tipo de cliente debe ser 'P' o 'E'")) : clientRepositoryOutPort.save(client))
	            
	        )
	        .map(savedClient -> "El cliente cuyo número de documento es " + savedClient.getNumberDocument() + " ha sido creado correctamente");
	}

	@Override
	public Mono<Client> findByNumberDocument(String numberDocument) {
		return clientRepositoryOutPort.findByNumberDocument(numberDocument);
	}

}

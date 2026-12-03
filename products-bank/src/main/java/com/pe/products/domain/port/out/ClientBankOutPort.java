package com.pe.products.domain.port.out;

import com.pe.products.infraestructure.adapter.out.external.bank.dto.ClientBankDto;

import reactor.core.publisher.Mono;

public interface ClientBankOutPort {
	
	Mono<ClientBankDto> findByNumberDocument(String numberDocument);

}

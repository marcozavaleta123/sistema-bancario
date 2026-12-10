package com.pe.products.domain.port.in;

import java.math.BigDecimal;

import com.pe.products.domain.model.PassiveProduct;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PassiveProductUseCase {
	
	Mono<String> create(PassiveProduct passiveProduct);
	
	Mono<PassiveProduct> findByAccountNumber(String accountNumber);

	Flux<PassiveProduct> findByNumberDocumentClient(String numberDocumentClient);

	Mono<PassiveProduct> findByNumberDebitCard(String numberDebitCard);

	Mono<Long> updateBalanceByAccountNumber(String accountNumber, BigDecimal balance);

}

package com.pe.products.domain.port.out;

import java.math.BigDecimal;

import com.pe.products.domain.model.PassiveProduct;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PassiveProductRepositoryOutPort {
	
	Mono<PassiveProduct> save(PassiveProduct passiveProduct);
	
	Mono<Long> countByNumberDocumentClientAndAccountType(String numberDocumentClient, String accountType);
	
	Mono<PassiveProduct> findByAccountNumber(String accountNumber);

	Flux<PassiveProduct> findByNumberDocumentClient(String numberDocumentClient);

	Mono<PassiveProduct> findByNumberDebitCard(String numberDebitCard);

	Mono<PassiveProduct> findByAccountNumberAndNumberDocumentClient(String accountNumber, String numberDocumentClient);

	Mono<Long> updateBalanceByAccountNumber(String accountNumber, BigDecimal balance);

	Mono<Long> assignDebitCardNumberIfUnassigned(
			String accountNumber, String numberDocumentClient, String numberDebitCard);

}

package com.pe.products.domain.port.out;

import java.math.BigDecimal;

import com.pe.products.domain.model.PassiveProduct;

import reactor.core.publisher.Mono;

public interface PassiveProductRepositoryOutPort {
	
	Mono<PassiveProduct> save(PassiveProduct passiveProduct);
	
	Mono<Long> countByNumberDocumentClientAndAccountType(String numberDocumentClient, String accountType);
	
	Mono<PassiveProduct> findByAccountNumber(String accountNumber);

	Mono<Long> updateBalanceByAccountNumber(String accountNumber, BigDecimal balance);

}

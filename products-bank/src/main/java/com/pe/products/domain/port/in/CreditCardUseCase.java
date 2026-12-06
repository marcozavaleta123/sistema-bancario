package com.pe.products.domain.port.in;

import java.math.BigDecimal;

import com.pe.products.domain.model.CreditCard;

import reactor.core.publisher.Mono;

public interface CreditCardUseCase {
	
	Mono<String> create(CreditCard creditCard);
	
	Mono<CreditCard> findByNumberDocumentClient(String numberDocumentClient);
	
	Mono<CreditCard> findByNumberCreditCard(String numberCreditCard);

	Mono<Long> updateConsumerCreditCard(String numberCreditCard, BigDecimal consumerCurrent);
	
}

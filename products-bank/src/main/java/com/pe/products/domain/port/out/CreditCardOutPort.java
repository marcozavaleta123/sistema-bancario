package com.pe.products.domain.port.out;

import java.math.BigDecimal;

import com.pe.products.domain.model.CreditCard;

import reactor.core.publisher.Mono;

public interface CreditCardOutPort {
	
	Mono<CreditCard> save(CreditCard creditCard);
	
	Mono<CreditCard> findByNumberDocumentClient(String numberDocumentClient);
	
	Mono<CreditCard> findByNumberCreditCard(String numberCreditCard);
	
	Mono<Long> updateConsumerCreditCard(String numberCreditCard, BigDecimal consumerCurrent);

}

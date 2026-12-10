package com.pe.products.domain.port.in;

import com.pe.products.domain.model.ConsumerCreditCard;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ConsumerCreditCardUseCase {
	
	Mono<String> create(ConsumerCreditCard consumer);

	Flux<ConsumerCreditCard> findLastTenByNumberCreditCard(String numberCreditCard);

}

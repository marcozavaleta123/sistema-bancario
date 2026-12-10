package com.pe.products.domain.port.out;

import com.pe.products.domain.model.ConsumerCreditCard;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ConsumerCreditCardRepositoryOutPort {
	
	Mono<ConsumerCreditCard> save(ConsumerCreditCard consumerCreditCard);
	
	Flux<ConsumerCreditCard> findLastTenByNumberCreditCard(String numberCreditCard);

}

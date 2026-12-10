package com.pe.products.domain.port.out;

import com.pe.products.domain.model.MovementDebitCard;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface MovementDebitCardRepositoryOutPort {

	Mono<MovementDebitCard> save(MovementDebitCard movement);

	Flux<MovementDebitCard> findLastTenByNumberDebitCard(String numberDebitCard);
}

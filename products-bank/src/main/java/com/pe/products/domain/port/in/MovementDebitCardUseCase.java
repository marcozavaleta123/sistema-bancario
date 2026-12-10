package com.pe.products.domain.port.in;

import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.domain.model.MovementDebitCardResult;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface MovementDebitCardUseCase {

	Mono<MovementDebitCardResult> publish(MovementDebitCard movement);

	Flux<MovementDebitCard> findLastTenByNumberDebitCard(String numberDebitCard);
}

package com.pe.products.domain.port.in;

import com.pe.products.domain.model.MovementDebitCard;

import reactor.core.publisher.Mono;

public interface ConsumeMovementDebitCardUseCase {

	Mono<Void> consume(MovementDebitCard movement);
}

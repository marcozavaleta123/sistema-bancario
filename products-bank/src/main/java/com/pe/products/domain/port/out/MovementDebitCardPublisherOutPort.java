package com.pe.products.domain.port.out;

import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.domain.model.MovementDebitCardResult;

import reactor.core.publisher.Mono;

public interface MovementDebitCardPublisherOutPort {

	Mono<MovementDebitCardResult> publish(MovementDebitCard movement);
}

package com.pe.products.domain.port.out;

import com.pe.products.domain.model.DebitCard;
import com.pe.products.domain.model.DebitCardRegistrationResult;

import reactor.core.publisher.Mono;

public interface DebitCardEventPublisherOutPort {

	Mono<DebitCardRegistrationResult> publish(DebitCard debitCard);
}

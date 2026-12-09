package com.pe.products.domain.port.in;

import com.pe.products.domain.model.DebitCard;
import com.pe.products.domain.model.DebitCardRegistrationResult;

import reactor.core.publisher.Mono;

public interface DebitCardUseCase {

	Mono<DebitCardRegistrationResult> register(DebitCard debitCard);
}

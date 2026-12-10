package com.pe.products.application.service;

import org.springframework.stereotype.Service;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.domain.model.MovementDebitCardResult;
import com.pe.products.domain.port.in.MovementDebitCardUseCase;
import com.pe.products.domain.port.in.PassiveProductUseCase;
import com.pe.products.domain.port.out.MovementDebitCardPublisherOutPort;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class MovementDebitCardService implements MovementDebitCardUseCase {

	private final MovementDebitCardPublisherOutPort movementDebitCardPublisherOutPort;
	private final PassiveProductUseCase passiveProductUseCase;

	@Override
	public Mono<MovementDebitCardResult> publish(MovementDebitCard movement) {
		return passiveProductUseCase.findByNumberDebitCard(movement.getNumberDebitCard())
				.switchIfEmpty(Mono.error(new AppException("El número de la tarjeta de débito ingresada no existe")))
				.then(movementDebitCardPublisherOutPort.publish(movement));
	}
}

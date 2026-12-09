package com.pe.products.application.service;

import org.springframework.stereotype.Service;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.model.DebitCard;
import com.pe.products.domain.model.DebitCardRegistrationResult;
import com.pe.products.domain.port.in.DebitCardUseCase;
import com.pe.products.domain.port.in.PassiveProductUseCase;
import com.pe.products.domain.port.out.ClientBankOutPort;
import com.pe.products.domain.port.out.DebitCardEventPublisherOutPort;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class DebitCardService implements DebitCardUseCase {

	private final DebitCardEventPublisherOutPort debitCardEventPublisherOutPort;
	private final ClientBankOutPort clientBankOutPort;
	private final PassiveProductUseCase passiveProductUseCase;	

	@Override
	public Mono<DebitCardRegistrationResult> register(DebitCard debitCard) {
		return clientBankOutPort.findByNumberDocument(debitCard.getNumberDocumentClient())
				.then(passiveProductUseCase.findByAccountNumber(debitCard.getAccountNumber()).switchIfEmpty(Mono.error(new AppException("El número de cuenta ingresado no existe"))))
				.then(debitCardEventPublisherOutPort.publish(debitCard));
	}
}

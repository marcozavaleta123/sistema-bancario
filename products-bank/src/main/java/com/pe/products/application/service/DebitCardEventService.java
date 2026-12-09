package com.pe.products.application.service;

import org.springframework.stereotype.Service;

import com.pe.products.domain.model.DebitCard;
import com.pe.products.domain.model.DebitCardRegistrationResult;
import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.port.in.ConsumeDebitCardEventUseCase;
import com.pe.products.domain.port.out.PassiveProductRepositoryOutPort;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class DebitCardEventService implements ConsumeDebitCardEventUseCase {

	private final PassiveProductRepositoryOutPort passiveProductRepositoryOutPort;

	@Override
	public Mono<DebitCardRegistrationResult.Status> consume(DebitCard debitCard) {
		return passiveProductRepositoryOutPort.assignDebitCardNumberIfUnassigned(
						debitCard.getAccountNumber(),
						debitCard.getNumberDocumentClient(),
						debitCard.getNumberDebitCard())
				.flatMap(updatedCount -> {
					if (updatedCount > 0) {
						return Mono.just(DebitCardRegistrationResult.Status.REGISTERED);
					}
					return passiveProductRepositoryOutPort.findByAccountNumberAndNumberDocumentClient(
									debitCard.getAccountNumber(), debitCard.getNumberDocumentClient())
							.map(PassiveProduct::getNumberDebitCard)
							.map(numberDebitCard -> numberDebitCard != null
									? DebitCardRegistrationResult.Status.ALREADY_EXISTS
									: DebitCardRegistrationResult.Status.PROCESSING_ERROR)
							.switchIfEmpty(Mono.just(DebitCardRegistrationResult.Status.ACCOUNT_NOT_FOUND));
				});
	}
}

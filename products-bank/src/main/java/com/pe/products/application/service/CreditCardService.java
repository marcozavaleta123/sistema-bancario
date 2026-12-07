package com.pe.products.application.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.pe.products.domain.model.CreditCard;
import com.pe.products.domain.port.in.CreditCardUseCase;
import com.pe.products.domain.port.out.ClientBankOutPort;
import com.pe.products.domain.port.out.CreditCardOutPort;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class CreditCardService implements CreditCardUseCase {
	
	private final CreditCardOutPort creditCardOutPort;
	private final ClientBankOutPort clientBankOutPort;
	
	@Override
	public Mono<String> create(CreditCard creditCard) {
		return clientBankOutPort.findByNumberDocument(creditCard.getNumberDocumentClient())
				.flatMap(clientBankDto -> {
					creditCard.setCreditType(clientBankDto.getTypeClient());
					return creditCardOutPort.save(creditCard);
				})
				.map(savedCreditCard -> "Se creó la tarjeta de crédito solicitada y se le asignó el código: " + savedCreditCard.getNumberCreditCard());
	}

	@Override
	public Mono<CreditCard> findByNumberDocumentClient(String numberDocumentClient) {
		return creditCardOutPort.findByNumberDocumentClient(numberDocumentClient);
				
	}

	@Override
	public Mono<CreditCard> findByNumberCreditCard(String numberCreditCard) {
		return creditCardOutPort.findByNumberCreditCard(numberCreditCard);
	}

	@Override
	public Mono<Long> updateConsumerCreditCard(String numberCreditCard, BigDecimal consumerCurrent) {
		return creditCardOutPort.updateConsumerCreditCard(numberCreditCard, consumerCurrent);
	}

}

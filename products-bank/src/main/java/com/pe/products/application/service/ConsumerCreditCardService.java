package com.pe.products.application.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.model.ConsumerCreditCard;
import com.pe.products.domain.model.CreditCard;
import com.pe.products.domain.port.in.ConsumerCreditCardUseCase;
import com.pe.products.domain.port.in.CreditCardUseCase;
import com.pe.products.domain.port.out.ConsumerCreditCardRepositoryOutPort;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ConsumerCreditCardService implements ConsumerCreditCardUseCase {

	private final ConsumerCreditCardRepositoryOutPort consumerRepositoryOutPort;
	private final CreditCardUseCase creditCardUseCase;
	
	@Override
	public Mono<String> create(ConsumerCreditCard consumer) {
		return creditCardUseCase.findByNumberCreditCard(consumer.getNumberCreditCard())
				.switchIfEmpty(Mono.error(new AppException("El número de la tarjeta de crédito : " + consumer.getNumberCreditCard() + " no es válido")))
				.flatMap(creditCard -> consumerCreditCard(creditCard, consumer))
				.map(response -> "Se procesó el consumo de la tarjeta de crédito correctamente");
	}

	@Override
	public Flux<ConsumerCreditCard> findLastTenByNumberCreditCard(String numberCreditCard) {
		return consumerRepositoryOutPort.findLastTenByNumberCreditCard(numberCreditCard);
	}
	
	private Mono<ConsumerCreditCard> consumerCreditCard(CreditCard creditCard, ConsumerCreditCard consumer) {
		BigDecimal consumerCurrent = creditCard.getConsumerCurrent();
		BigDecimal newConsumer = consumerCurrent.add(consumer.getAmount());
		
		if(newConsumer.compareTo(creditCard.getLimitCreditCard()) > 0) {
			return Mono.error(new AppException("El monto a pagar excede el limite de su tarjeta de crédito"));
		}
		
		return creditCardUseCase.updateConsumerCreditCard(creditCard.getNumberCreditCard(), newConsumer)
				 .then(Mono.defer(() -> consumerRepositoryOutPort.save(consumer)));
		
	}

}

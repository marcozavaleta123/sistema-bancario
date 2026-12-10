package com.pe.products.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.pe.products.domain.model.ConsumerCreditCard;
import com.pe.products.domain.port.in.CreditCardUseCase;
import com.pe.products.domain.port.out.ConsumerCreditCardRepositoryOutPort;

import reactor.core.publisher.Flux;

class ConsumerCreditCardServiceTest {

	@Test
	void findLastTenByNumberCreditCardDelegatesToRepositoryOutputPort() {
		ConsumerCreditCardRepositoryOutPort repositoryOutPort = mock(ConsumerCreditCardRepositoryOutPort.class);
		ConsumerCreditCardService service = new ConsumerCreditCardService(
				repositoryOutPort, mock(CreditCardUseCase.class));
		ConsumerCreditCard consumer = ConsumerCreditCard.builder()
				.numberCreditCard("123")
				.amount(new BigDecimal("10"))
				.build();
		when(repositoryOutPort.findLastTenByNumberCreditCard("123")).thenReturn(Flux.just(consumer));

		ConsumerCreditCard result = service.findLastTenByNumberCreditCard("123").blockFirst();

		assertEquals(consumer, result);
		verify(repositoryOutPort).findLastTenByNumberCreditCard("123");
	}
}

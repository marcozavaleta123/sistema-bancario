package com.pe.products.application.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.products.domain.model.ConsumerCreditCard;
import com.pe.products.domain.port.in.CreditCardUseCase;
import com.pe.products.domain.port.out.ConsumerCreditCardRepositoryOutPort;

import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ConsumerCreditCardServiceTest {

	@Mock
	private ConsumerCreditCardRepositoryOutPort repositoryOutPort;

	@Mock
	private CreditCardUseCase creditCardUseCase;

	@InjectMocks
	private ConsumerCreditCardService service;

	@Test
	void findLastTenByNumberCreditCardDelegatesToRepositoryOutputPort() {
		ConsumerCreditCard consumer = ConsumerCreditCard.builder()
				.numberCreditCard("123")
				.amount(new BigDecimal("10"))
				.build();
		when(repositoryOutPort.findLastTenByNumberCreditCard("123")).thenReturn(Flux.just(consumer));

		StepVerifier.create(service.findLastTenByNumberCreditCard("123"))
				.expectNext(consumer)
				.verifyComplete();

		verify(repositoryOutPort).findLastTenByNumberCreditCard("123");
	}
}

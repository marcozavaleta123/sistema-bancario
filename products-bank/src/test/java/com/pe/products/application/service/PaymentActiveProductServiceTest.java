package com.pe.products.application.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.products.domain.model.PaymentActiveProduct;
import com.pe.products.domain.port.in.ActiveProductUseCase;
import com.pe.products.domain.port.out.PaymentActiveProductRepositoryOutPort;

import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class PaymentActiveProductServiceTest {

	@Mock
	private ActiveProductUseCase activeProductUseCase;

	@Mock
	private PaymentActiveProductRepositoryOutPort repositoryOutPort;

	@InjectMocks
	private PaymentActiveProductService service;

	@Test
	void findByCodeCreditDelegatesToRepositoryOutputPort() {
		// Given
		PaymentActiveProduct payment = PaymentActiveProduct.builder()
				.codeCredit("credit-1")
				.amountPaid(new BigDecimal("25"))
				.reamainingBalance(new BigDecimal("75"))
				.build();
		when(repositoryOutPort.findByCodeCredit("credit-1")).thenReturn(Flux.just(payment));

		// When & Then
		StepVerifier.create(service.findByCodeCredit("credit-1"))
				.expectNext(payment)
				.verifyComplete();

		verify(repositoryOutPort).findByCodeCredit("credit-1");
		verifyNoInteractions(activeProductUseCase);
	}
}

package com.pe.products.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.pe.products.domain.model.PaymentActiveProduct;
import com.pe.products.domain.port.in.ActiveProductUseCase;
import com.pe.products.domain.port.out.PaymentActiveProductRepositoryOutPort;

import reactor.core.publisher.Flux;

class PaymentActiveProductServiceTest {

	@Test
	void findByCodeCreditDelegatesToRepositoryOutputPort() {
		PaymentActiveProductRepositoryOutPort repositoryOutPort =
				mock(PaymentActiveProductRepositoryOutPort.class);
		PaymentActiveProductService service = new PaymentActiveProductService(
				mock(ActiveProductUseCase.class), repositoryOutPort);
		PaymentActiveProduct payment = PaymentActiveProduct.builder()
				.codeCredit("credit-1")
				.amountPaid(new BigDecimal("25"))
				.reamainingBalance(new BigDecimal("75"))
				.build();
		when(repositoryOutPort.findByCodeCredit("credit-1")).thenReturn(Flux.just(payment));

		PaymentActiveProduct result = service.findByCodeCredit("credit-1").blockFirst();

		assertEquals(payment, result);
		verify(repositoryOutPort).findByCodeCredit("credit-1");
	}
}

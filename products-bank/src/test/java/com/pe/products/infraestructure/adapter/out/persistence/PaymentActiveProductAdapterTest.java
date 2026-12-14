package com.pe.products.infraestructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.products.infraestructure.persistence.document.PaymentActiveProductDocument;
import com.pe.products.infraestructure.persistence.repository.PaymentActiveProductRepository;

import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class PaymentActiveProductAdapterTest {

	@Mock
	private PaymentActiveProductRepository repository;

	@InjectMocks
	private PaymentActiveProductAdapter adapter;

	@Test
	void findByCodeCreditMapsAllPaymentDocuments() {
		// Given
		LocalDateTime datePayment = LocalDateTime.of(2026, 12, 1, 10, 30);
		PaymentActiveProductDocument document = PaymentActiveProductDocument.builder()
				.codeCredit("credit-1")
				.amountPaid(new BigDecimal("25"))
				.reamainingBalance(new BigDecimal("75"))
				.datePayment(datePayment)
				.build();
		when(repository.findByCodeCredit("credit-1")).thenReturn(Flux.just(document));

		// When & Then
		StepVerifier.create(adapter.findByCodeCredit("credit-1"))
				.assertNext(payment -> {
					assertEquals("credit-1", payment.getCodeCredit());
					assertEquals(new BigDecimal("25"), payment.getAmountPaid());
					assertEquals(new BigDecimal("75"), payment.getReamainingBalance());
					assertEquals(datePayment, payment.getDatePayment());
				})
				.verifyComplete();

		verify(repository).findByCodeCredit("credit-1");
	}
}

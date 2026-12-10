package com.pe.products.infraestructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.pe.products.infraestructure.persistence.document.PaymentActiveProductDocument;
import com.pe.products.infraestructure.persistence.repository.PaymentActiveProductRepository;

import reactor.core.publisher.Flux;

class PaymentActiveProductAdapterTest {

	@Test
	void findByCodeCreditMapsAllPaymentDocuments() {
		PaymentActiveProductRepository repository = mock(PaymentActiveProductRepository.class);
		PaymentActiveProductAdapter adapter = new PaymentActiveProductAdapter(repository);
		LocalDateTime datePayment = LocalDateTime.of(2026, 12, 1, 10, 30);
		PaymentActiveProductDocument document = PaymentActiveProductDocument.builder()
				.codeCredit("credit-1")
				.amountPaid(new BigDecimal("25"))
				.reamainingBalance(new BigDecimal("75"))
				.datePayment(datePayment)
				.build();
		when(repository.findByCodeCredit("credit-1")).thenReturn(Flux.just(document));

		var payments = adapter.findByCodeCredit("credit-1").collectList().block();

		verify(repository).findByCodeCredit("credit-1");
		assertEquals(1, payments.size());
		assertEquals("credit-1", payments.get(0).getCodeCredit());
		assertEquals(new BigDecimal("25"), payments.get(0).getAmountPaid());
		assertEquals(new BigDecimal("75"), payments.get(0).getReamainingBalance());
		assertEquals(datePayment, payments.get(0).getDatePayment());
	}
}

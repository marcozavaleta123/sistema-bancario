package com.pe.products.infraestructure.adapter.in.delegate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;

import com.pe.products.api.dto.ActiveProductPaymentsResponse;
import com.pe.products.domain.model.ActiveProduct;
import com.pe.products.domain.model.PaymentActiveProduct;
import com.pe.products.domain.port.in.ActiveProductUseCase;
import com.pe.products.domain.port.in.PaymentActiveProductUseCase;

import reactor.core.publisher.Flux;

class ActiveProductPaymentHistoryApiDelegateTest {

	@Test
	void returnsEachActiveProductWithItsCorrespondingPayments() {
		ActiveProductUseCase activeProductUseCase = mock(ActiveProductUseCase.class);
		PaymentActiveProductUseCase paymentUseCase = mock(PaymentActiveProductUseCase.class);
		ActiveProductApiDelegateImpl delegate = new ActiveProductApiDelegateImpl(
				activeProductUseCase, paymentUseCase);
		ActiveProduct firstProduct = ActiveProduct.builder()
				.numberDocumentClient("123")
				.codeCredit("credit-1")
				.creditType("P")
				.amountCredits(new BigDecimal("100"))
				.amountPaid(new BigDecimal("25"))
				.dateEnd(LocalDate.of(2027, 1, 1))
				.build();
		ActiveProduct secondProduct = ActiveProduct.builder()
				.numberDocumentClient("123")
				.codeCredit("credit-2")
				.creditType("P")
				.amountCredits(new BigDecimal("200"))
				.amountPaid(BigDecimal.ZERO)
				.dateEnd(LocalDate.of(2027, 2, 1))
				.build();
		PaymentActiveProduct payment = PaymentActiveProduct.builder()
				.codeCredit("credit-1")
				.amountPaid(new BigDecimal("25"))
				.reamainingBalance(new BigDecimal("75"))
				.datePayment(LocalDateTime.of(2026, 12, 1, 10, 30))
				.build();
		when(activeProductUseCase.findByNumberDocumentClient("123"))
				.thenReturn(Flux.just(firstProduct, secondProduct));
		when(paymentUseCase.findByCodeCredit("credit-1")).thenReturn(Flux.just(payment));
		when(paymentUseCase.findByCodeCredit("credit-2")).thenReturn(Flux.empty());

		var response = delegate.getActiveProductPayments("123", mock(ServerWebExchange.class)).block();
		List<ActiveProductPaymentsResponse> results = response.getBody().collectList().block();

		verify(activeProductUseCase).findByNumberDocumentClient("123");
		verify(paymentUseCase).findByCodeCredit("credit-1");
		verify(paymentUseCase).findByCodeCredit("credit-2");
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(2, results.size());
		assertEquals("credit-1", results.get(0).getActiveProduct().getCodeCredit());
		assertEquals(1, results.get(0).getPaymentActiveProducts().size());
		assertEquals("credit-1", results.get(0).getPaymentActiveProducts().get(0).getCodeCredit());
		assertEquals(new BigDecimal("25"), results.get(0).getPaymentActiveProducts().get(0).getAmountPaid());
		assertEquals("credit-2", results.get(1).getActiveProduct().getCodeCredit());
		assertEquals(0, results.get(1).getPaymentActiveProducts().size());
	}
}

package com.pe.products.infraestructure.adapter.in.delegate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;

import com.pe.products.api.dto.ActiveProductResponse;
import com.pe.products.domain.model.ActiveProduct;
import com.pe.products.domain.port.in.ActiveProductUseCase;
import com.pe.products.domain.port.in.PaymentActiveProductUseCase;

import reactor.core.publisher.Flux;

class ActiveProductApiDelegateImplTest {

	@Test
	void getActiveProductsReturnsTheRequestedClientCredits() {
		ActiveProductUseCase activeProductUseCase = mock(ActiveProductUseCase.class);
		ActiveProductApiDelegateImpl delegate = new ActiveProductApiDelegateImpl(
				activeProductUseCase, mock(PaymentActiveProductUseCase.class));
		LocalDate dateEnd = LocalDate.of(2027, 1, 1);
		ActiveProduct product = ActiveProduct.builder()
				.numberDocumentClient("123")
				.codeCredit("credit-1")
				.creditType("P")
				.amountCredits(new BigDecimal("100"))
				.amountPaid(new BigDecimal("25"))
				.dateEnd(dateEnd)
				.build();
		when(activeProductUseCase.findByNumberDocumentClient("123")).thenReturn(Flux.just(product));

		var response = delegate.getActiveProducts("123", mock(ServerWebExchange.class)).block();
		ActiveProductResponse responseProduct = response.getBody().blockFirst();

		verify(activeProductUseCase).findByNumberDocumentClient("123");
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals("123", responseProduct.getNumberDocumentClient());
		assertEquals("credit-1", responseProduct.getCodeCredit());
		assertEquals("PERSONAL", responseProduct.getCreditType());
		assertEquals(new BigDecimal("100"), responseProduct.getAmountCredits());
		assertEquals(new BigDecimal("25"), responseProduct.getAmountPaid());
		assertEquals(dateEnd, responseProduct.getDateEnd());
	}
}

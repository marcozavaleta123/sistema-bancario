package com.pe.products.infraestructure.adapter.in.delegate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;

import com.pe.products.domain.model.ActiveProduct;
import com.pe.products.domain.port.in.ActiveProductUseCase;
import com.pe.products.domain.port.in.PaymentActiveProductUseCase;

import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ActiveProductApiDelegateImplTest {

	@Mock
	private ActiveProductUseCase activeProductUseCase;

	@Mock
	private PaymentActiveProductUseCase paymentActiveProductUseCase;

	@Mock
	private ServerWebExchange exchange;

	@InjectMocks
	private ActiveProductApiDelegateImpl delegate;

	@Test
	void getActiveProductsReturnsTheRequestedClientCredits() {
		// Given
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

		// When & Then
		StepVerifier.create(delegate.getActiveProducts("123", exchange))
				.assertNext(response -> {
					assertEquals(HttpStatus.OK, response.getStatusCode());
					assertNotNull(response.getBody());

					StepVerifier.create(response.getBody())
							.assertNext(responseProduct -> {
								assertEquals("123", responseProduct.getNumberDocumentClient());
								assertEquals("credit-1", responseProduct.getCodeCredit());
								assertEquals("PERSONAL", responseProduct.getCreditType());
								assertEquals(new BigDecimal("100"), responseProduct.getAmountCredits());
								assertEquals(new BigDecimal("25"), responseProduct.getAmountPaid());
								assertEquals(dateEnd, responseProduct.getDateEnd());
							})
							.verifyComplete();
				})
				.verifyComplete();

		verify(activeProductUseCase).findByNumberDocumentClient("123");
		verifyNoInteractions(paymentActiveProductUseCase);
	}
}

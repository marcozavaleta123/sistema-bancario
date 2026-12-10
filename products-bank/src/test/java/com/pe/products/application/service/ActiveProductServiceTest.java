package com.pe.products.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.pe.products.domain.model.ActiveProduct;
import com.pe.products.domain.port.out.ActiveProductRepositoryOutPort;
import com.pe.products.domain.port.out.ClientBankOutPort;

import reactor.core.publisher.Flux;

class ActiveProductServiceTest {

	@Test
	void findByNumberDocumentClientDelegatesToRepositoryOutputPort() {
		ActiveProductRepositoryOutPort repositoryOutPort = mock(ActiveProductRepositoryOutPort.class);
		ActiveProductService service = new ActiveProductService(repositoryOutPort, mock(ClientBankOutPort.class));
		ActiveProduct product = ActiveProduct.builder()
				.numberDocumentClient("123")
				.codeCredit("credit-1")
				.creditType("P")
				.amountCredits(new BigDecimal("100"))
				.amountPaid(new BigDecimal("25"))
				.dateEnd(LocalDate.of(2027, 1, 1))
				.build();
		when(repositoryOutPort.findByNumberDocumentClient("123")).thenReturn(Flux.just(product));

		var result = service.findByNumberDocumentClient("123").collectList().block();

		assertEquals(1, result.size());
		assertEquals(product, result.get(0));
		verify(repositoryOutPort).findByNumberDocumentClient("123");
	}
}

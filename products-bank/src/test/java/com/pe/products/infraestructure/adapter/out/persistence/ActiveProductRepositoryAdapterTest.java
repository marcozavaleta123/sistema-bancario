package com.pe.products.infraestructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.pe.products.infraestructure.persistence.document.ActiveProductDocument;
import com.pe.products.infraestructure.persistence.repository.ActiveProductRepository;

import reactor.core.publisher.Flux;

class ActiveProductRepositoryAdapterTest {

	@Test
	void findByNumberDocumentClientMapsAllMongoDocuments() {
		ActiveProductRepository repository = mock(ActiveProductRepository.class);
		ActiveProductRepositoryAdapter adapter = new ActiveProductRepositoryAdapter(repository);
		ActiveProductDocument document = ActiveProductDocument.builder()
				.numberDocumentClient("123")
				.codeCredit("credit-1")
				.creditType("P")
				.amountCredits(new BigDecimal("100"))
				.amountPaid(new BigDecimal("25"))
				.dateEnd(LocalDate.of(2027, 1, 1))
				.build();
		when(repository.findByNumberDocumentClient("123")).thenReturn(Flux.just(document));

		var products = adapter.findByNumberDocumentClient("123").collectList().block();

		verify(repository).findByNumberDocumentClient("123");
		assertEquals(1, products.size());
		assertEquals("123", products.get(0).getNumberDocumentClient());
		assertEquals("credit-1", products.get(0).getCodeCredit());
		assertEquals("P", products.get(0).getCreditType());
		assertEquals(new BigDecimal("100"), products.get(0).getAmountCredits());
		assertEquals(new BigDecimal("25"), products.get(0).getAmountPaid());
		assertEquals(LocalDate.of(2027, 1, 1), products.get(0).getDateEnd());
	}
}

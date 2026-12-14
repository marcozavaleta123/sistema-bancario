package com.pe.products.infraestructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.products.infraestructure.persistence.document.ActiveProductDocument;
import com.pe.products.infraestructure.persistence.repository.ActiveProductRepository;

import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ActiveProductRepositoryAdapterTest {

	@Mock
	private ActiveProductRepository repository;

	@InjectMocks
	private ActiveProductRepositoryAdapter adapter;

	@Test
	void findByNumberDocumentClientMapsAllMongoDocuments() {
		// Given
		LocalDate dateEnd = LocalDate.of(2027, 1, 1);
		ActiveProductDocument document = ActiveProductDocument.builder()
				.numberDocumentClient("123")
				.codeCredit("credit-1")
				.creditType("P")
				.amountCredits(new BigDecimal("100"))
				.amountPaid(new BigDecimal("25"))
				.dateEnd(dateEnd)
				.build();
		when(repository.findByNumberDocumentClient("123")).thenReturn(Flux.just(document));

		// When & Then
		StepVerifier.create(adapter.findByNumberDocumentClient("123"))
				.assertNext(product -> {
					assertEquals("123", product.getNumberDocumentClient());
					assertEquals("credit-1", product.getCodeCredit());
					assertEquals("P", product.getCreditType());
					assertEquals(new BigDecimal("100"), product.getAmountCredits());
					assertEquals(new BigDecimal("25"), product.getAmountPaid());
					assertEquals(dateEnd, product.getDateEnd());
				})
				.verifyComplete();

		verify(repository).findByNumberDocumentClient("123");
	}
}

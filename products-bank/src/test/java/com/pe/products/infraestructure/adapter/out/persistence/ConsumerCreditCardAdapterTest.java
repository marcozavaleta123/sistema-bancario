package com.pe.products.infraestructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.pe.products.infraestructure.persistence.document.ConsumerCreditCardDocument;
import com.pe.products.infraestructure.persistence.repository.ConsumerCreditCardRepository;

import reactor.core.publisher.Flux;

class ConsumerCreditCardAdapterTest {

	@Test
	void findLastTenByNumberCreditCardQueriesNewestTenAndMapsDocuments() {
		ConsumerCreditCardRepository repository = mock(ConsumerCreditCardRepository.class);
		ConsumerCreditCardAdapter adapter = new ConsumerCreditCardAdapter(repository);
		LocalDateTime consumerDate = LocalDateTime.of(2025, 1, 2, 3, 4);
		ConsumerCreditCardDocument document = ConsumerCreditCardDocument.builder()
				.numberCreditCard("123")
				.amount(new BigDecimal("10"))
				.description("purchase")
				.consumerDate(consumerDate)
				.build();
		when(repository.findTop10ByNumberCreditCardOrderByConsumerDateDesc("123"))
				.thenReturn(Flux.just(document));

		var result = adapter.findLastTenByNumberCreditCard("123").blockFirst();

		verify(repository).findTop10ByNumberCreditCardOrderByConsumerDateDesc("123");
		assertEquals("123", result.getNumberCreditCard());
		assertEquals(new BigDecimal("10"), result.getAmount());
		assertEquals("purchase", result.getDescription());
		assertEquals(consumerDate, result.getConsumerDate());
	}
}

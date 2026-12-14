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

import com.pe.products.infraestructure.persistence.document.ConsumerCreditCardDocument;
import com.pe.products.infraestructure.persistence.repository.ConsumerCreditCardRepository;

import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ConsumerCreditCardAdapterTest {

	@Mock
	private ConsumerCreditCardRepository repository;

	@InjectMocks
	private ConsumerCreditCardAdapter adapter;

	@Test
	void findLastTenByNumberCreditCardQueriesNewestTenAndMapsDocuments() {
		// Given
		LocalDateTime consumerDate = LocalDateTime.of(2025, 1, 2, 3, 4);
		ConsumerCreditCardDocument document = ConsumerCreditCardDocument.builder()
				.numberCreditCard("123")
				.amount(new BigDecimal("10"))
				.description("purchase")
				.consumerDate(consumerDate)
				.build();
		when(repository.findTop10ByNumberCreditCardOrderByConsumerDateDesc("123"))
				.thenReturn(Flux.just(document));

		// When & Then
		StepVerifier.create(adapter.findLastTenByNumberCreditCard("123"))
				.assertNext(result -> {
					assertEquals("123", result.getNumberCreditCard());
					assertEquals(new BigDecimal("10"), result.getAmount());
					assertEquals("purchase", result.getDescription());
					assertEquals(consumerDate, result.getConsumerDate());
				})
				.verifyComplete();

		verify(repository).findTop10ByNumberCreditCardOrderByConsumerDateDesc("123");
	}
}

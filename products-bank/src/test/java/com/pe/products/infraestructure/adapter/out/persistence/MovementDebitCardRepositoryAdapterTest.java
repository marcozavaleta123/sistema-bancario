package com.pe.products.infraestructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.infraestructure.persistence.document.MovementDebitCardDocument;
import com.pe.products.infraestructure.persistence.repository.MovementDebitCardRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

class MovementDebitCardRepositoryAdapterTest {

	@Test
	void saveMapsMovementFieldsToMongoDocument() {
		MovementDebitCardRepository repository = mock(MovementDebitCardRepository.class);
		MovementDebitCardRepositoryAdapter adapter = new MovementDebitCardRepositoryAdapter(repository);
		MovementDebitCard movement = MovementDebitCard.builder()
				.numberDebitCard("123")
				.typeMovement("R")
				.amount(new BigDecimal("10"))
				.description("abc")
				.build();
		when(repository.save(any(MovementDebitCardDocument.class)))
				.thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

		MovementDebitCard saved = adapter.save(movement).block();

		ArgumentCaptor<MovementDebitCardDocument> captor = ArgumentCaptor.forClass(MovementDebitCardDocument.class);
		verify(repository).save(captor.capture());
		assertEquals("123", captor.getValue().getNumberDebitCard());
		assertEquals("R", captor.getValue().getTypeMovement());
		assertEquals(new BigDecimal("10"), captor.getValue().getAmount());
		assertEquals("abc", captor.getValue().getDescription());
		assertEquals(movement.getNumberDebitCard(), saved.getNumberDebitCard());
		assertNotNull(captor.getValue().getMovementDate());
	}

	@Test
	void findLastTenByNumberDebitCardQueriesNewestTenAndMapsDocuments() {
		MovementDebitCardRepository repository = mock(MovementDebitCardRepository.class);
		MovementDebitCardRepositoryAdapter adapter = new MovementDebitCardRepositoryAdapter(repository);
		LocalDateTime movementDate = LocalDateTime.of(2025, 1, 2, 3, 4);
		MovementDebitCardDocument document = MovementDebitCardDocument.builder()
				.numberDebitCard("123")
				.typeMovement("PAGO")
				.amount(new BigDecimal("10"))
				.description("purchase")
				.movementDate(movementDate)
				.build();
		when(repository.findTop10ByNumberDebitCardOrderByMovementDateDesc("123"))
				.thenReturn(Flux.just(document));

		MovementDebitCard result = adapter.findLastTenByNumberDebitCard("123").blockFirst();

		verify(repository).findTop10ByNumberDebitCardOrderByMovementDateDesc("123");
		assertEquals("123", result.getNumberDebitCard());
		assertEquals("PAGO", result.getTypeMovement());
		assertEquals(new BigDecimal("10"), result.getAmount());
		assertEquals("purchase", result.getDescription());
		assertEquals(movementDate, result.getMovementDate());
	}
}

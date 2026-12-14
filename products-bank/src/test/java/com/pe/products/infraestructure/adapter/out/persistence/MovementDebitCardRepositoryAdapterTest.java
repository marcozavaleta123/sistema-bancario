package com.pe.products.infraestructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.infraestructure.persistence.document.MovementDebitCardDocument;
import com.pe.products.infraestructure.persistence.repository.MovementDebitCardRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class MovementDebitCardRepositoryAdapterTest {

	@Mock
	private MovementDebitCardRepository repository;

	@InjectMocks
	private MovementDebitCardRepositoryAdapter adapter;

	@Captor
	private ArgumentCaptor<MovementDebitCardDocument> documentCaptor;

	@Test
	void saveMapsMovementFieldsToMongoDocument() {
		// Given
		MovementDebitCard movement = MovementDebitCard.builder()
				.numberDebitCard("123")
				.typeMovement("R")
				.amount(new BigDecimal("10"))
				.description("abc")
				.build();
		when(repository.save(any(MovementDebitCardDocument.class)))
				.thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

		// When & Then
		StepVerifier.create(adapter.save(movement))
				.assertNext(saved -> assertEquals(movement.getNumberDebitCard(), saved.getNumberDebitCard()))
				.verifyComplete();

		verify(repository).save(documentCaptor.capture());
		MovementDebitCardDocument captured = documentCaptor.getValue();
		assertEquals("123", captured.getNumberDebitCard());
		assertEquals("R", captured.getTypeMovement());
		assertEquals(new BigDecimal("10"), captured.getAmount());
		assertEquals("abc", captured.getDescription());
		assertNotNull(captured.getMovementDate());
	}

	@Test
	void findLastTenByNumberDebitCardQueriesNewestTenAndMapsDocuments() {
		// Given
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

		// When & Then
		StepVerifier.create(adapter.findLastTenByNumberDebitCard("123"))
				.assertNext(result -> {
					assertEquals("123", result.getNumberDebitCard());
					assertEquals("PAGO", result.getTypeMovement());
					assertEquals(new BigDecimal("10"), result.getAmount());
					assertEquals("purchase", result.getDescription());
					assertEquals(movementDate, result.getMovementDate());
				})
				.verifyComplete();

		verify(repository).findTop10ByNumberDebitCardOrderByMovementDateDesc("123");
	}
}

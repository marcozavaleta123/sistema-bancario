package com.pe.products.infraestructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.infraestructure.persistence.document.MovementDebitCardDocument;
import com.pe.products.infraestructure.persistence.repository.MovementDebitCardRepository;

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
	}
}

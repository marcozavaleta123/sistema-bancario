package com.pe.products.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.domain.port.out.MovementDebitCardRepositoryOutPort;

import reactor.core.publisher.Mono;

class ConsumeMovementDebitCardServiceTest {
/**
	@Test
	void consumePersistsMovementBeforeCompleting() {
		MovementDebitCardRepositoryOutPort repositoryOutPort = mock(MovementDebitCardRepositoryOutPort.class);
		ConsumeMovementDebitCardService service = new ConsumeMovementDebitCardService(repositoryOutPort);
		MovementDebitCard movement = MovementDebitCard.builder()
				.numberDebitCard("123")
				.typeMovement("R")
				.amount(new BigDecimal("10"))
				.description("abc")
				.build();
		when(repositoryOutPort.save(any(MovementDebitCard.class))).thenReturn(Mono.just(movement));

		service.consume(movement).block();

		verify(repositoryOutPort).save(movement);
	}**/
}

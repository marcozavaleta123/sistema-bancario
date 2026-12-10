package com.pe.products.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.domain.model.MovementDebitCardResult;
import com.pe.products.domain.port.out.MovementDebitCardPublisherOutPort;

import reactor.core.publisher.Mono;

class MovementDebitCardServiceTest {
/**
	@Test
	void publishDelegatesMovementToKafkaOutputPort() {
		MovementDebitCardPublisherOutPort publisherOutPort = mock(MovementDebitCardPublisherOutPort.class);
		MovementDebitCardService service = new MovementDebitCardService(publisherOutPort);
		MovementDebitCard movement = MovementDebitCard.builder()
				.numberDebitCard("123")
				.amount(new java.math.BigDecimal("10"))
				.description("abc")
				.build();
		when(publisherOutPort.publish(any(MovementDebitCard.class))).thenReturn(
				Mono.just(new MovementDebitCardResult(MovementDebitCardResult.Status.SAVED, "Guardado")));

		MovementDebitCardResult result = service.publish(movement).block();

		verify(publisherOutPort).publish(movement);
		assertEquals(MovementDebitCardResult.Status.SAVED, result.status());
	}**/
}

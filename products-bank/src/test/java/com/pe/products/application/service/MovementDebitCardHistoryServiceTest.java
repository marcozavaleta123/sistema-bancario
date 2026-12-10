package com.pe.products.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.domain.port.in.PassiveProductUseCase;
import com.pe.products.domain.port.out.MovementDebitCardPublisherOutPort;
import com.pe.products.domain.port.out.MovementDebitCardRepositoryOutPort;

import reactor.core.publisher.Flux;

class MovementDebitCardHistoryServiceTest {

	@Test
	void findLastTenByNumberDebitCardDelegatesToRepositoryOutputPort() {
		MovementDebitCardRepositoryOutPort repositoryOutPort = mock(MovementDebitCardRepositoryOutPort.class);
		MovementDebitCardService service = new MovementDebitCardService(
				mock(MovementDebitCardPublisherOutPort.class),
				mock(PassiveProductUseCase.class),
				repositoryOutPort);
		MovementDebitCard movement = MovementDebitCard.builder()
				.numberDebitCard("123")
				.typeMovement("PAGO")
				.amount(new BigDecimal("10"))
				.description("purchase")
				.build();
		when(repositoryOutPort.findLastTenByNumberDebitCard("123")).thenReturn(Flux.just(movement));

		MovementDebitCard result = service.findLastTenByNumberDebitCard("123").blockFirst();

		assertEquals(movement, result);
		verify(repositoryOutPort).findLastTenByNumberDebitCard("123");
	}
}

package com.pe.products.application.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.domain.port.in.PassiveProductUseCase;
import com.pe.products.domain.port.out.MovementDebitCardPublisherOutPort;
import com.pe.products.domain.port.out.MovementDebitCardRepositoryOutPort;

import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class MovementDebitCardHistoryServiceTest {

	@Mock
	private MovementDebitCardPublisherOutPort publisherOutPort;

	@Mock
	private PassiveProductUseCase passiveProductUseCase;

	@Mock
	private MovementDebitCardRepositoryOutPort repositoryOutPort;

	@InjectMocks
	private MovementDebitCardService service;

	@Test
	void findLastTenByNumberDebitCardDelegatesToRepositoryOutputPort() {
		// Given
		MovementDebitCard movement = MovementDebitCard.builder()
				.numberDebitCard("123")
				.typeMovement("PAGO")
				.amount(new BigDecimal("10"))
				.description("purchase")
				.build();
		when(repositoryOutPort.findLastTenByNumberDebitCard("123")).thenReturn(Flux.just(movement));

		// When & Then
		StepVerifier.create(service.findLastTenByNumberDebitCard("123"))
				.expectNext(movement)
				.verifyComplete();

		verify(repositoryOutPort).findLastTenByNumberDebitCard("123");
		verifyNoInteractions(publisherOutPort, passiveProductUseCase);
	}
}

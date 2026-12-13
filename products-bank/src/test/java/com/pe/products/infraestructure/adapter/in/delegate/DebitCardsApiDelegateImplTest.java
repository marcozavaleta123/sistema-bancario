package com.pe.products.infraestructure.adapter.in.delegate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;

import com.pe.products.api.dto.DebitCardRequest;
import com.pe.products.api.dto.MovementDebitCardRequest;
import com.pe.products.domain.model.DebitCard;
import com.pe.products.domain.model.DebitCardRegistrationResult;
import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.domain.model.MovementDebitCardResult;
import com.pe.products.domain.port.in.DebitCardUseCase;
import com.pe.products.domain.port.in.MovementDebitCardUseCase;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

class DebitCardsApiDelegateImplTest {

	@Test
	void createDebitCardMapsRequestAndReturnsCreatedAfterReply() {
		DebitCardUseCase useCase = mock(DebitCardUseCase.class);
		MovementDebitCardUseCase movementUseCase = mock(MovementDebitCardUseCase.class);
		DebitCardsApiDelegateImpl delegate = new DebitCardsApiDelegateImpl(useCase, movementUseCase);
		DebitCardRequest request = new DebitCardRequest("123", "123456");
		when(useCase.register(any(DebitCard.class)))
				.thenReturn(Mono.just(new DebitCardRegistrationResult(
						DebitCardRegistrationResult.Status.REGISTERED, "Registrada")));

		var response = delegate.createDebitCard(Mono.just(request), mock(ServerWebExchange.class)).block();

		ArgumentCaptor<DebitCard> captor = ArgumentCaptor.forClass(DebitCard.class);
		verify(useCase).register(captor.capture());
		assertEquals("123", captor.getValue().getNumberDocumentClient());
		assertEquals("123456", captor.getValue().getAccountNumber());
		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertEquals("Registrada", response.getBody().getMessage());
	}

	@Test
	void createDebitCardReturnsNotFoundWhenAccountDoesNotExist() {
		DebitCardUseCase useCase = mock(DebitCardUseCase.class);
		MovementDebitCardUseCase movementUseCase = mock(MovementDebitCardUseCase.class);
		DebitCardsApiDelegateImpl delegate = new DebitCardsApiDelegateImpl(useCase, movementUseCase);
		when(useCase.register(any(DebitCard.class)))
				.thenReturn(Mono.just(new DebitCardRegistrationResult(
						DebitCardRegistrationResult.Status.ACCOUNT_NOT_FOUND, "Cuenta no encontrada")));

		var response = delegate.createDebitCard(
				Mono.just(new DebitCardRequest("123", "123456")), mock(ServerWebExchange.class)).block();

		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
	}

	@Test
	void createDebitCardReturnsConflictWhenAccountAlreadyHasOne() {
		DebitCardUseCase useCase = mock(DebitCardUseCase.class);
		MovementDebitCardUseCase movementUseCase = mock(MovementDebitCardUseCase.class);
		DebitCardsApiDelegateImpl delegate = new DebitCardsApiDelegateImpl(useCase, movementUseCase);
		when(useCase.register(any(DebitCard.class)))
				.thenReturn(Mono.just(new DebitCardRegistrationResult(
						DebitCardRegistrationResult.Status.ALREADY_EXISTS,
						"La cuenta ya tiene una tarjeta de débito asociada")));

		var response = delegate.createDebitCard(
				Mono.just(new DebitCardRequest("123", "123456")), mock(ServerWebExchange.class)).block();

		assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
	}

	@Test
	void createDebitCardMovementPublishesTheRequestAndReturnsAccepted() {
		DebitCardUseCase debitCardUseCase = mock(DebitCardUseCase.class);
		MovementDebitCardUseCase movementUseCase = mock(MovementDebitCardUseCase.class);
		DebitCardsApiDelegateImpl delegate = new DebitCardsApiDelegateImpl(debitCardUseCase, movementUseCase);
		MovementDebitCardRequest request = new MovementDebitCardRequest("123", new java.math.BigDecimal("10"), "abc");
		when(movementUseCase.publish(any(MovementDebitCard.class)))
				.thenReturn(Mono.just(new MovementDebitCardResult(
						MovementDebitCardResult.Status.SAVED, "Movimiento guardado")));

		var response = delegate.createDebitCardMovement(
				Mono.just(request), mock(ServerWebExchange.class)).block();

		ArgumentCaptor<MovementDebitCard> captor = ArgumentCaptor.forClass(MovementDebitCard.class);
		verify(movementUseCase).publish(captor.capture());
		assertEquals("123", captor.getValue().getNumberDebitCard());
		assertEquals(new java.math.BigDecimal("10"), captor.getValue().getAmount());
		assertEquals("abc", captor.getValue().getDescription());
		assertEquals("PAGO", captor.getValue().getTypeMovement());
		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertEquals("Movimiento guardado", response.getBody().getMessage());
	}

	@Test
	void getLastTenDebitCardMovementsMapsTheFilteredHistory() {
		DebitCardUseCase debitCardUseCase = mock(DebitCardUseCase.class);
		MovementDebitCardUseCase movementUseCase = mock(MovementDebitCardUseCase.class);
		DebitCardsApiDelegateImpl delegate = new DebitCardsApiDelegateImpl(debitCardUseCase, movementUseCase);
		LocalDateTime movementDate = LocalDateTime.of(2025, 1, 2, 3, 4);
		MovementDebitCard movement = MovementDebitCard.builder()
				.numberDebitCard("123")
				.typeMovement("PAGO")
				.amount(new java.math.BigDecimal("10"))
				.description("purchase")
				.movementDate(movementDate)
				.build();
		when(movementUseCase.findLastTenByNumberDebitCard("123")).thenReturn(Flux.just(movement));

		var response = delegate.getLastTenDebitCardMovements("123", mock(ServerWebExchange.class)).block();
		var item = response.getBody().blockFirst();

		verify(movementUseCase).findLastTenByNumberDebitCard("123");
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals("123", item.getNumberDebitCard());
		assertEquals("PAGO", item.getTypeMovement());
		assertEquals(new java.math.BigDecimal("10"), item.getAmount());
		assertEquals("purchase", item.getDescription());
		assertEquals(movementDate, item.getMovementDate());
	}
}

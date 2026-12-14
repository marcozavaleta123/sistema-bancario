package com.pe.products.infraestructure.adapter.in.delegate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class DebitCardsApiDelegateImplTest {

	@Mock
	private DebitCardUseCase debitCardUseCase;

	@Mock
	private MovementDebitCardUseCase movementDebitCardUseCase;

	@Mock
	private ServerWebExchange exchange;

	@InjectMocks
	private DebitCardsApiDelegateImpl delegate;

	@Captor
	private ArgumentCaptor<DebitCard> debitCardCaptor;

	@Captor
	private ArgumentCaptor<MovementDebitCard> movementCaptor;

	@Test
	void createDebitCardMapsRequestAndReturnsCreatedAfterReply() {
		// Given
		DebitCardRequest request = new DebitCardRequest("123", "123456");
		when(debitCardUseCase.register(any(DebitCard.class)))
				.thenReturn(Mono.just(new DebitCardRegistrationResult(
						DebitCardRegistrationResult.Status.REGISTERED, "Registrada")));

		// When & Then
		StepVerifier.create(delegate.createDebitCard(Mono.just(request), exchange))
				.assertNext(response -> {
					assertEquals(HttpStatus.CREATED, response.getStatusCode());
					assertNotNull(response.getBody());
					assertEquals("Registrada", response.getBody().getMessage());
				})
				.verifyComplete();

		verify(debitCardUseCase).register(debitCardCaptor.capture());
		assertEquals("123", debitCardCaptor.getValue().getNumberDocumentClient());
		assertEquals("123456", debitCardCaptor.getValue().getAccountNumber());
		verifyNoInteractions(movementDebitCardUseCase);
	}

	@Test
	void createDebitCardReturnsNotFoundWhenAccountDoesNotExist() {
		// Given
		when(debitCardUseCase.register(any(DebitCard.class)))
				.thenReturn(Mono.just(new DebitCardRegistrationResult(
						DebitCardRegistrationResult.Status.ACCOUNT_NOT_FOUND, "Cuenta no encontrada")));

		// When & Then
		StepVerifier.create(delegate.createDebitCard(Mono.just(new DebitCardRequest("123", "123456")), exchange))
				.assertNext(response -> assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode()))
				.verifyComplete();

		verifyNoInteractions(movementDebitCardUseCase);
	}

	@Test
	void createDebitCardReturnsConflictWhenAccountAlreadyHasOne() {
		// Given
		when(debitCardUseCase.register(any(DebitCard.class)))
				.thenReturn(Mono.just(new DebitCardRegistrationResult(
						DebitCardRegistrationResult.Status.ALREADY_EXISTS,
						"La cuenta ya tiene una tarjeta de débito asociada")));

		// When & Then
		StepVerifier.create(delegate.createDebitCard(Mono.just(new DebitCardRequest("123", "123456")), exchange))
				.assertNext(response -> assertEquals(HttpStatus.CONFLICT, response.getStatusCode()))
				.verifyComplete();

		verifyNoInteractions(movementDebitCardUseCase);
	}

	@Test
	void createDebitCardMovementPublishesTheRequestAndReturnsCreated() {
		// Given
		MovementDebitCardRequest request = new MovementDebitCardRequest("123", new BigDecimal("10"), "abc");
		when(movementDebitCardUseCase.publish(any(MovementDebitCard.class)))
				.thenReturn(Mono.just(new MovementDebitCardResult(
						MovementDebitCardResult.Status.SAVED, "Movimiento guardado")));

		// When & Then
		StepVerifier.create(delegate.createDebitCardMovement(Mono.just(request), exchange))
				.assertNext(response -> {
					assertEquals(HttpStatus.CREATED, response.getStatusCode());
					assertNotNull(response.getBody());
					assertEquals("Movimiento guardado", response.getBody().getMessage());
				})
				.verifyComplete();

		verify(movementDebitCardUseCase).publish(movementCaptor.capture());
		assertEquals("123", movementCaptor.getValue().getNumberDebitCard());
		assertEquals(new BigDecimal("10"), movementCaptor.getValue().getAmount());
		assertEquals("abc", movementCaptor.getValue().getDescription());
		assertEquals("PAGO", movementCaptor.getValue().getTypeMovement());
		verifyNoInteractions(debitCardUseCase);
	}

	@Test
	void getLastTenDebitCardMovementsMapsTheFilteredHistory() {
		// Given
		LocalDateTime movementDate = LocalDateTime.of(2025, 1, 2, 3, 4);
		MovementDebitCard movement = MovementDebitCard.builder()
				.numberDebitCard("123")
				.typeMovement("PAGO")
				.amount(new BigDecimal("10"))
				.description("purchase")
				.movementDate(movementDate)
				.build();
		when(movementDebitCardUseCase.findLastTenByNumberDebitCard("123")).thenReturn(Flux.just(movement));

		// When & Then
		StepVerifier.create(delegate.getLastTenDebitCardMovements("123", exchange))
				.assertNext(response -> {
					assertEquals(HttpStatus.OK, response.getStatusCode());
					assertNotNull(response.getBody());

					StepVerifier.create(response.getBody())
							.assertNext(item -> {
								assertEquals("123", item.getNumberDebitCard());
								assertEquals("PAGO", item.getTypeMovement());
								assertEquals(new BigDecimal("10"), item.getAmount());
								assertEquals("purchase", item.getDescription());
								assertEquals(movementDate, item.getMovementDate());
							})
							.verifyComplete();
				})
				.verifyComplete();

		verify(movementDebitCardUseCase).findLastTenByNumberDebitCard("123");
		verifyNoInteractions(debitCardUseCase);
	}
}

package com.pe.products.infraestructure.adapter.in.delegate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;

import com.pe.products.api.dto.DebitCardRequest;
import com.pe.products.domain.model.DebitCard;
import com.pe.products.domain.model.DebitCardRegistrationResult;
import com.pe.products.domain.port.in.DebitCardUseCase;

import reactor.core.publisher.Mono;

class DebitCardsApiDelegateImplTest {

	@Test
	void createDebitCardMapsRequestAndReturnsCreatedAfterReply() {
		DebitCardUseCase useCase = mock(DebitCardUseCase.class);
		DebitCardsApiDelegateImpl delegate = new DebitCardsApiDelegateImpl(useCase);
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
		DebitCardsApiDelegateImpl delegate = new DebitCardsApiDelegateImpl(useCase);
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
		DebitCardsApiDelegateImpl delegate = new DebitCardsApiDelegateImpl(useCase);
		when(useCase.register(any(DebitCard.class)))
				.thenReturn(Mono.just(new DebitCardRegistrationResult(
						DebitCardRegistrationResult.Status.ALREADY_EXISTS,
						"La cuenta ya tiene una tarjeta de débito asociada")));

		var response = delegate.createDebitCard(
				Mono.just(new DebitCardRequest("123", "123456")), mock(ServerWebExchange.class)).block();

		assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
	}
}

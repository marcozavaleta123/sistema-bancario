package com.pe.products.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.model.DebitCard;
import com.pe.products.domain.model.DebitCardRegistrationResult;
import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.port.in.PassiveProductUseCase;
import com.pe.products.domain.port.out.ClientBankOutPort;
import com.pe.products.domain.port.out.DebitCardEventPublisherOutPort;
import com.pe.products.infraestructure.adapter.out.external.bank.dto.ClientBankDto;

import reactor.core.publisher.Mono;

class DebitCardServiceTest {

	@Test
	void registerPublishesCardAfterClientAndAccountAreFound() {
		DebitCardEventPublisherOutPort eventPublisher = mock(DebitCardEventPublisherOutPort.class);
		ClientBankOutPort clientBankOutPort = mock(ClientBankOutPort.class);
		PassiveProductUseCase passiveProductUseCase = mock(PassiveProductUseCase.class);
		DebitCardService service = new DebitCardService(eventPublisher, clientBankOutPort, passiveProductUseCase);
		DebitCard debitCard = DebitCard.builder()
				.numberDocumentClient("12345678")
				.accountNumber("001234")
				.build();
		DebitCardRegistrationResult expected = new DebitCardRegistrationResult(
				DebitCardRegistrationResult.Status.REGISTERED, "Debit card registered");
		when(clientBankOutPort.findByNumberDocument("12345678"))
				.thenReturn(Mono.just(new ClientBankDto(null, "V", "12345678", null, null, null)));
		when(passiveProductUseCase.findByAccountNumber("001234"))
				.thenReturn(Mono.just(PassiveProduct.builder().accountNumber("001234").build()));
		when(eventPublisher.publish(debitCard)).thenReturn(Mono.just(expected));

		DebitCardRegistrationResult result = service.register(debitCard).block();

		assertEquals(expected, result);
		verify(clientBankOutPort).findByNumberDocument("12345678");
		verify(passiveProductUseCase).findByAccountNumber("001234");
		verify(eventPublisher).publish(debitCard);
	}

	@Test
	void registerReturnsErrorAndDoesNotPublishWhenAccountDoesNotExist() {
		DebitCardEventPublisherOutPort eventPublisher = mock(DebitCardEventPublisherOutPort.class);
		ClientBankOutPort clientBankOutPort = mock(ClientBankOutPort.class);
		PassiveProductUseCase passiveProductUseCase = mock(PassiveProductUseCase.class);
		DebitCardService service = new DebitCardService(eventPublisher, clientBankOutPort, passiveProductUseCase);
		DebitCard debitCard = DebitCard.builder()
				.numberDocumentClient("12345678")
				.accountNumber("missing")
				.build();
		AtomicBoolean published = new AtomicBoolean();
		when(clientBankOutPort.findByNumberDocument("12345678")).thenReturn(Mono.just(new ClientBankDto()));
		when(passiveProductUseCase.findByAccountNumber("missing")).thenReturn(Mono.empty());
		when(eventPublisher.publish(debitCard)).thenReturn(Mono.defer(() -> {
			published.set(true);
			return Mono.just(new DebitCardRegistrationResult(
					DebitCardRegistrationResult.Status.REGISTERED, "Debit card registered"));
		}));

		AppException exception = assertThrows(AppException.class, () -> service.register(debitCard).block());

		assertEquals("El número de cuenta ingresado no existe", exception.getMessage());
		assertFalse(published.get());
	}

	@Test
	void registerStopsWhenClientLookupFails() {
		DebitCardEventPublisherOutPort eventPublisher = mock(DebitCardEventPublisherOutPort.class);
		ClientBankOutPort clientBankOutPort = mock(ClientBankOutPort.class);
		PassiveProductUseCase passiveProductUseCase = mock(PassiveProductUseCase.class);
		DebitCardService service = new DebitCardService(eventPublisher, clientBankOutPort, passiveProductUseCase);
		DebitCard debitCard = DebitCard.builder()
				.numberDocumentClient("12345678")
				.accountNumber("001234")
				.build();
		AtomicBoolean published = new AtomicBoolean();
		when(clientBankOutPort.findByNumberDocument("12345678"))
				.thenReturn(Mono.error(new IllegalStateException("Client service unavailable")));
		when(passiveProductUseCase.findByAccountNumber("001234"))
				.thenReturn(Mono.just(PassiveProduct.builder().accountNumber("001234").build()));
		when(eventPublisher.publish(debitCard)).thenReturn(Mono.defer(() -> {
			published.set(true);
			return Mono.just(new DebitCardRegistrationResult(
					DebitCardRegistrationResult.Status.REGISTERED, "Debit card registered"));
		}));

		assertThrows(IllegalStateException.class, () -> service.register(debitCard).block());

		assertFalse(published.get());
	}
}

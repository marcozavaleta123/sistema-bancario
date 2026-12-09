package com.pe.products.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.pe.products.domain.model.DebitCard;
import com.pe.products.domain.model.DebitCardRegistrationResult;
import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.port.out.PassiveProductRepositoryOutPort;

import reactor.core.publisher.Mono;

class DebitCardEventServiceTest {

	@Test
	void consumeUpdatesDebitCardNumberOnPassiveProduct() {
		PassiveProductRepositoryOutPort repositoryOutPort = mock(PassiveProductRepositoryOutPort.class);
		DebitCardEventService service = new DebitCardEventService(repositoryOutPort);
		DebitCard debitCard = debitCard();
		when(repositoryOutPort.assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456"))
				.thenReturn(Mono.just(1L));

		assertEquals(DebitCardRegistrationResult.Status.REGISTERED, service.consume(debitCard).block());
		verify(repositoryOutPort).assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456");
	}

	@Test
	void consumeReportsAlreadyAssignedCardWhenAtomicUpdateFindsExistingNumber() {
		PassiveProductRepositoryOutPort repositoryOutPort = mock(PassiveProductRepositoryOutPort.class);
		DebitCardEventService service = new DebitCardEventService(repositoryOutPort);
		when(repositoryOutPort.assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456"))
				.thenReturn(Mono.just(0L));
		when(repositoryOutPort.findByAccountNumberAndNumberDocumentClient("123456", "123"))
				.thenReturn(Mono.just(PassiveProduct.builder().numberDebitCard("already-assigned").build()));

		assertEquals(DebitCardRegistrationResult.Status.ALREADY_EXISTS, service.consume(debitCard()).block());
	}

	@Test
	void consumeReportsMissingAccountWhenAtomicUpdateDoesNotMatch() {
		PassiveProductRepositoryOutPort repositoryOutPort = mock(PassiveProductRepositoryOutPort.class);
		DebitCardEventService service = new DebitCardEventService(repositoryOutPort);
		when(repositoryOutPort.assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456"))
				.thenReturn(Mono.just(0L));
		when(repositoryOutPort.findByAccountNumberAndNumberDocumentClient("123456", "123"))
				.thenReturn(Mono.empty());

		assertEquals(DebitCardRegistrationResult.Status.ACCOUNT_NOT_FOUND, service.consume(debitCard()).block());
	}

	private static DebitCard debitCard() {
		return DebitCard.builder()
				.numberDocumentClient("123")
				.accountNumber("123456")
				.numberDebitCard("1234567890123456")
				.build();
	}
}

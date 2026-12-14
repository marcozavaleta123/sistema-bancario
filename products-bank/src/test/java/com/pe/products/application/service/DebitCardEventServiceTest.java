package com.pe.products.application.service;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.products.domain.model.DebitCard;
import com.pe.products.domain.model.DebitCardRegistrationResult;
import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.port.out.PassiveProductRepositoryOutPort;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class DebitCardEventServiceTest {

	@Mock
	private PassiveProductRepositoryOutPort repositoryOutPort;

	@InjectMocks
	private DebitCardEventService service;

	@Test
	void consumeUpdatesDebitCardNumberOnPassiveProduct() {
		// Given
		DebitCard debitCard = debitCard();
		when(repositoryOutPort.assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456"))
				.thenReturn(Mono.just(1L));

		// When & Then
		StepVerifier.create(service.consume(debitCard))
				.expectNext(DebitCardRegistrationResult.Status.REGISTERED)
				.verifyComplete();

		verify(repositoryOutPort).assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456");
		verify(repositoryOutPort, never()).findByAccountNumberAndNumberDocumentClient(anyString(), anyString());
	}

	@Test
	void consumeReportsAlreadyAssignedCardWhenAtomicUpdateFindsExistingNumber() {
		// Given
		when(repositoryOutPort.assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456"))
				.thenReturn(Mono.just(0L));
		when(repositoryOutPort.findByAccountNumberAndNumberDocumentClient("123456", "123"))
				.thenReturn(Mono.just(PassiveProduct.builder().numberDebitCard("already-assigned").build()));

		// When & Then
		StepVerifier.create(service.consume(debitCard()))
				.expectNext(DebitCardRegistrationResult.Status.ALREADY_EXISTS)
				.verifyComplete();

		verify(repositoryOutPort).findByAccountNumberAndNumberDocumentClient("123456", "123");
	}

	@Test
	void consumeReportsMissingAccountWhenAtomicUpdateDoesNotMatch() {
		// Given
		when(repositoryOutPort.assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456"))
				.thenReturn(Mono.just(0L));
		when(repositoryOutPort.findByAccountNumberAndNumberDocumentClient("123456", "123"))
				.thenReturn(Mono.empty());

		// When & Then
		StepVerifier.create(service.consume(debitCard()))
				.expectNext(DebitCardRegistrationResult.Status.ACCOUNT_NOT_FOUND)
				.verifyComplete();

		verify(repositoryOutPort).findByAccountNumberAndNumberDocumentClient("123456", "123");
	}

	private static DebitCard debitCard() {
		return DebitCard.builder()
				.numberDocumentClient("123")
				.accountNumber("123456")
				.numberDebitCard("1234567890123456")
				.build();
	}
}

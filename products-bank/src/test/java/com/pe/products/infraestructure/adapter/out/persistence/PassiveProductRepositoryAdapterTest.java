package com.pe.products.infraestructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.products.domain.enums.TypePassiveProductEnum;
import com.pe.products.infraestructure.persistence.document.PassiveProductDocument;
import com.pe.products.infraestructure.persistence.repository.PassiveProductRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class PassiveProductRepositoryAdapterTest {

	@Mock
	private PassiveProductRepository repository;

	@InjectMocks
	private PassiveProductRepositoryAdapter adapter;

	@Test
	void findByNumberDebitCardMapsTheMongoDocument() {
		// Given
		PassiveProductDocument document = PassiveProductDocument.builder()
				.accountType(TypePassiveProductEnum.A)
				.accountNumber("123456")
				.numberDocumentClient("123")
				.numberDebitCard("1234567890123456")
				.build();
		when(repository.findByNumberDebitCard("1234567890123456")).thenReturn(Mono.just(document));

		// When & Then
		StepVerifier.create(adapter.findByNumberDebitCard("1234567890123456"))
				.assertNext(product -> {
					assertEquals("1234567890123456", product.getNumberDebitCard());
					assertEquals("123456", product.getAccountNumber());
				})
				.verifyComplete();

		verify(repository).findByNumberDebitCard("1234567890123456");
	}

	@Test
	void findByNumberDocumentClientMapsAllMongoDocuments() {
		// Given
		PassiveProductDocument firstDocument = PassiveProductDocument.builder()
				.accountType(TypePassiveProductEnum.A)
				.accountNumber("456")
				.numberDocumentClient("123")
				.build();
		PassiveProductDocument secondDocument = PassiveProductDocument.builder()
				.accountType(TypePassiveProductEnum.C)
				.accountNumber("789")
				.numberDocumentClient("123")
				.build();
		when(repository.findByNumberDocumentClient("123")).thenReturn(Flux.just(firstDocument, secondDocument));

		// When & Then
		StepVerifier.create(adapter.findByNumberDocumentClient("123"))
				.assertNext(first -> assertEquals("456", first.getAccountNumber()))
				.assertNext(second -> assertEquals("789", second.getAccountNumber()))
				.verifyComplete();

		verify(repository).findByNumberDocumentClient("123");
	}

	@Test
	void assignDebitCardNumberIfUnassignedUpdatesMatchingAccountAndClient() {
		// Given
		when(repository.assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456"))
				.thenReturn(Mono.just(1L));

		// When & Then
		StepVerifier.create(adapter.assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456"))
				.expectNext(1L)
				.verifyComplete();

		verify(repository).assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456");
	}
}

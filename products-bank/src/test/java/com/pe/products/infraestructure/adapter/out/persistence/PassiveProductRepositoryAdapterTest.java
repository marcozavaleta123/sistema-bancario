package com.pe.products.infraestructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.pe.products.domain.enums.TypePassiveProductEnum;
import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.infraestructure.persistence.document.PassiveProductDocument;
import com.pe.products.infraestructure.persistence.repository.PassiveProductRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

class PassiveProductRepositoryAdapterTest {

	@Test
	void findByNumberDebitCardMapsTheMongoDocument() {
		PassiveProductRepository repository = mock(PassiveProductRepository.class);
		PassiveProductRepositoryAdapter adapter = new PassiveProductRepositoryAdapter(repository);
		PassiveProductDocument document = PassiveProductDocument.builder()
				.accountType(TypePassiveProductEnum.A)
				.accountNumber("123456")
				.numberDocumentClient("123")
				.numberDebitCard("1234567890123456")
				.build();
		when(repository.findByNumberDebitCard("1234567890123456")).thenReturn(Mono.just(document));

		PassiveProduct product = adapter.findByNumberDebitCard("1234567890123456").block();

		assertEquals("1234567890123456", product.getNumberDebitCard());
		assertEquals("123456", product.getAccountNumber());
		verify(repository).findByNumberDebitCard("1234567890123456");
	}

	@Test
	void findByNumberDocumentClientMapsAllMongoDocuments() {
		PassiveProductRepository repository = mock(PassiveProductRepository.class);
		PassiveProductRepositoryAdapter adapter = new PassiveProductRepositoryAdapter(repository);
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

		var products = adapter.findByNumberDocumentClient("123").collectList().block();

		assertEquals(2, products.size());
		assertEquals("456", products.get(0).getAccountNumber());
		assertEquals("789", products.get(1).getAccountNumber());
		verify(repository).findByNumberDocumentClient("123");
	}

	@Test
	void assignDebitCardNumberIfUnassignedUpdatesMatchingAccountAndClient() {
		PassiveProductRepository repository = mock(PassiveProductRepository.class);
		PassiveProductRepositoryAdapter adapter = new PassiveProductRepositoryAdapter(repository);
		when(repository.assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456"))
				.thenReturn(Mono.just(1L));

		Long updatedCount = adapter.assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456").block();

		assertEquals(1L, updatedCount);
		verify(repository).assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456");
	}
}

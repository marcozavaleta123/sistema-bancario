package com.pe.products.infraestructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.pe.products.domain.model.MobileWallet;
import com.pe.products.infraestructure.persistence.document.MobileWalletDocument;
import com.pe.products.infraestructure.persistence.repository.MobileWalletRepository;

import reactor.core.publisher.Mono;

class MobileWalletRepositoryAdapterTest {
/**
	@Test
	void saveMapsWalletToMongoDocument() {
		MobileWalletRepository repository = mock(MobileWalletRepository.class);
		MobileWalletRepositoryAdapter adapter = new MobileWalletRepositoryAdapter(repository);
		MobileWallet mobileWallet = MobileWallet.builder()
				.documentType("DNI")
				.numberDocument("12345678")
				.cellular("999111222")
				.imei("imei")
				.email("user@example.com")
				.build();
		when(repository.save(any(MobileWalletDocument.class)))
				.thenReturn(Mono.just(MobileWalletDocument.builder().build()));

		adapter.save(mobileWallet).block();

		ArgumentCaptor<MobileWalletDocument> documentCaptor = ArgumentCaptor.forClass(MobileWalletDocument.class);
		verify(repository).save(documentCaptor.capture());
		MobileWalletDocument document = documentCaptor.getValue();
		assertEquals("DNI", document.getDocumentType());
		assertEquals("account-1", document.getAccountNumber());
		assertEquals("12345678", document.getNumberDocument());
		assertEquals("999111222", document.getCellular());
		assertEquals("imei", document.getImei());
		assertEquals("user@example.com", document.getEmail());
	}

	@Test
	void findByCellularMapsMongoDocumentToWallet() {
		MobileWalletRepository repository = mock(MobileWalletRepository.class);
		MobileWalletRepositoryAdapter adapter = new MobileWalletRepositoryAdapter(repository);
		MobileWalletDocument document = MobileWalletDocument.builder()
				.documentType("DNI")
				.accountNumber("account-1")
				.numberDocument("12345678")
				.cellular("999111222")
				.imei("imei")
				.email("user@example.com")
				.build();
		when(repository.findByCellular("999111222")).thenReturn(Mono.just(document));

		MobileWallet result = adapter.findByCellular("999111222").block();

		assertEquals("DNI", result.getDocumentType());
		assertEquals("12345678", result.getNumberDocument());
		assertEquals("999111222", result.getCellular());
		assertEquals("imei", result.getImei());
		assertEquals("user@example.com", result.getEmail());
		verify(repository).findByCellular("999111222");
	}**/

	@Test
	void findByNumberDocumentUsesDocumentLookup() {
		MobileWalletRepository repository = mock(MobileWalletRepository.class);
		MobileWalletRepositoryAdapter adapter = new MobileWalletRepositoryAdapter(repository);
		MobileWalletDocument document = MobileWalletDocument.builder()
				.documentType("DNI")
				.numberDocument("12345678")
				.cellular("999111222")
				.build();
		when(repository.findByNumberDocument("12345678")).thenReturn(Mono.just(document));

		MobileWallet result = adapter.findByNumberDocument("12345678").block();

		assertEquals("12345678", result.getNumberDocument());
		verify(repository).findByNumberDocument("12345678");
	}
}

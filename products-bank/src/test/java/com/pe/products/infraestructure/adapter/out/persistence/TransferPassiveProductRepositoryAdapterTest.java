package com.pe.products.infraestructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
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

import com.pe.products.domain.model.TransferPassiveProduct;
import com.pe.products.infraestructure.persistence.document.TransferPassiveProductDocument;
import com.pe.products.infraestructure.persistence.repository.TransferPassiveProductRepository;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class TransferPassiveProductRepositoryAdapterTest {

	@Mock
	private TransferPassiveProductRepository repository;

	@InjectMocks
	private TransferPassiveProductRepositoryAdapter adapter;

	@Captor
	private ArgumentCaptor<TransferPassiveProductDocument> documentCaptor;

	@Test
	void saveMapsTransferDetailsToMongoDocument() {
		// Given
		LocalDateTime registeredAt = LocalDateTime.of(2026, 12, 9, 2, 0);
		TransferPassiveProduct transfer = TransferPassiveProduct.builder()
				.accountNumber1("source-account")
				.accountNumber2("destination-account")
				.operation("TRANSFERENCIA")
				.amount(new BigDecimal("25.50"))
				.dateRegister(registeredAt)
				.build();
		when(repository.save(any(TransferPassiveProductDocument.class)))
				.thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

		// When & Then
		StepVerifier.create(adapter.save(transfer))
				.assertNext(saved -> assertEquals(transfer.getAccountNumber1(), saved.getAccountNumber1()))
				.verifyComplete();

		verify(repository).save(documentCaptor.capture());
		TransferPassiveProductDocument captured = documentCaptor.getValue();
		assertEquals("source-account", captured.getAccountNumber1());
		assertEquals("destination-account", captured.getAccountNumber2());
		assertEquals("TRANSFERENCIA", captured.getOperation());
		assertEquals(new BigDecimal("25.50"), captured.getAmount());
		assertEquals(registeredAt, captured.getDateRegister());
	}
}

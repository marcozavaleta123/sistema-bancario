package com.pe.products.infraestructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.pe.products.domain.model.TransferPassiveProduct;
import com.pe.products.infraestructure.persistence.document.TransferPassiveProductDocument;
import com.pe.products.infraestructure.persistence.repository.TransferPassiveProductRepository;

import reactor.core.publisher.Mono;

class TransferPassiveProductRepositoryAdapterTest {

	@Test
	void saveMapsTransferDetailsToMongoDocument() {
		TransferPassiveProductRepository repository = mock(TransferPassiveProductRepository.class);
		TransferPassiveProductRepositoryAdapter adapter = new TransferPassiveProductRepositoryAdapter(repository);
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

		TransferPassiveProduct saved = adapter.save(transfer).block();

		ArgumentCaptor<TransferPassiveProductDocument> captor =
				ArgumentCaptor.forClass(TransferPassiveProductDocument.class);
		verify(repository).save(captor.capture());
		assertEquals("source-account", captor.getValue().getAccountNumber1());
		assertEquals("destination-account", captor.getValue().getAccountNumber2());
		assertEquals("TRANSFERENCIA", captor.getValue().getOperation());
		assertEquals(new BigDecimal("25.50"), captor.getValue().getAmount());
		assertEquals(registeredAt, captor.getValue().getDateRegister());
		assertEquals(transfer.getAccountNumber1(), saved.getAccountNumber1());
	}
}

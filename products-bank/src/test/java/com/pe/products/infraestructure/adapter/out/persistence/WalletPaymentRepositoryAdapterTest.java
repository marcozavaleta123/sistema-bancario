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

import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.infraestructure.persistence.document.WalletPaymentDocument;
import com.pe.products.infraestructure.persistence.repository.WalletPaymentRepository;

import reactor.core.publisher.Mono;

class WalletPaymentRepositoryAdapterTest {
/**
	@Test
	void saveMapsPaymentToWalletPaymentsDocument() {
		WalletPaymentRepository repository = mock(WalletPaymentRepository.class);
		WalletPaymentRepositoryAdapter adapter = new WalletPaymentRepositoryAdapter(repository);
		MobileWalletPayment payment = MobileWalletPayment.builder()
				.cellular1("999111222")
				.cellular2("888111222")
				.amount(new BigDecimal("25.50"))
				.description("transfer")
				.dateRegister(LocalDateTime.of(2026, 12, 8, 19, 0))
				.build();
		when(repository.save(any(WalletPaymentDocument.class)))
				.thenReturn(Mono.just(WalletPaymentDocument.builder().build()));

		adapter.save(payment).block();

		ArgumentCaptor<WalletPaymentDocument> documentCaptor = ArgumentCaptor.forClass(WalletPaymentDocument.class);
		verify(repository).save(documentCaptor.capture());
		assertEquals("999111222", documentCaptor.getValue().getCellular1());
		assertEquals("888111222", documentCaptor.getValue().getCellular2());
		assertEquals(new BigDecimal("25.50"), documentCaptor.getValue().getAmount());
		assertEquals("transfer", documentCaptor.getValue().getDescription());
		assertEquals(LocalDateTime.of(2026, 12, 8, 19, 0), documentCaptor.getValue().getDateRegister());
	}**/
}

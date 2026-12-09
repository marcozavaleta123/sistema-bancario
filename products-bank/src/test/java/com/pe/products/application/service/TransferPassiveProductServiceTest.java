package com.pe.products.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.pe.products.domain.model.TransferPassiveProduct;
import com.pe.products.domain.port.out.TransferPassiveProductRepositoryOutPort;

import reactor.core.publisher.Mono;

class TransferPassiveProductServiceTest {
/**
	@Test
	void transferSavesTransferDetailsAndRegistrationMetadata() {
		TransferPassiveProductRepositoryOutPort repositoryOutPort =
				mock(TransferPassiveProductRepositoryOutPort.class);
		TransferPassiveProductService service = new TransferPassiveProductService(repositoryOutPort);
		TransferPassiveProduct transfer = TransferPassiveProduct.builder()
				.accountNumber1("source-account")
				.accountNumber2("destination-account")
				.amount(new BigDecimal("25.50"))
				.build();
		when(repositoryOutPort.save(any(TransferPassiveProduct.class)))
				.thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

		String result = service.transfer(transfer).block();

		ArgumentCaptor<TransferPassiveProduct> captor = ArgumentCaptor.forClass(TransferPassiveProduct.class);
		verify(repositoryOutPort).save(captor.capture());
		assertEquals("source-account", captor.getValue().getAccountNumber1());
		assertEquals("destination-account", captor.getValue().getAccountNumber2());
		assertEquals(new BigDecimal("25.50"), captor.getValue().getAmount());
		assertEquals("TRANSFERENCIA", captor.getValue().getOperation());
		assertNotNull(captor.getValue().getDateRegister());
		assertEquals("La transferencia se registró correctamente", result);
	}**/
}

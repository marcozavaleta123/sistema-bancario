package com.pe.products.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.port.in.CreditCardUseCase;
import com.pe.products.domain.port.out.ClientBankOutPort;
import com.pe.products.domain.port.out.PassiveProductRepositoryOutPort;
import com.pe.products.infraestructure.adapter.out.external.bank.dto.ClientBankDto;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

class PassiveProductServiceTest {

	@Test
	void findByNumberDebitCardDelegatesToRepositoryOutputPort() {
		PassiveProductRepositoryOutPort repositoryOutPort = mock(PassiveProductRepositoryOutPort.class);
		PassiveProductService service = new PassiveProductService(
				repositoryOutPort, mock(ClientBankOutPort.class), mock(CreditCardUseCase.class));
		PassiveProduct product = PassiveProduct.builder()
				.numberDebitCard("1234567890123456")
				.accountNumber("123456")
				.build();
		when(repositoryOutPort.findByNumberDebitCard("1234567890123456")).thenReturn(Mono.just(product));

		PassiveProduct result = service.findByNumberDebitCard("1234567890123456").block();

		assertEquals(product, result);
		verify(repositoryOutPort).findByNumberDebitCard("1234567890123456");
	}

	@Test
	void findByNumberDocumentClientDelegatesToRepositoryOutputPort() {
		PassiveProductRepositoryOutPort repositoryOutPort = mock(PassiveProductRepositoryOutPort.class);
		ClientBankOutPort clientBankOutPort = mock(ClientBankOutPort.class);
		PassiveProductService service = new PassiveProductService(
				repositoryOutPort, clientBankOutPort, mock(CreditCardUseCase.class));
		PassiveProduct product = PassiveProduct.builder()
				.numberDocumentClient("123")
				.accountNumber("456")
				.build();
		when(clientBankOutPort.findByNumberDocument("123"))
				.thenReturn(Mono.just(new ClientBankDto(null, "P", "123", null, null, null)));
		when(repositoryOutPort.findByNumberDocumentClient("123")).thenReturn(Flux.just(product));

		var result = service.findByNumberDocumentClient("123").collectList().block();

		assertEquals(1, result.size());
		assertEquals(product, result.get(0));
		verify(clientBankOutPort).findByNumberDocument("123");
		verify(repositoryOutPort).findByNumberDocumentClient("123");
	}
}

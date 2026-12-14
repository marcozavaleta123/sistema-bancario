package com.pe.products.application.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.port.in.CreditCardUseCase;
import com.pe.products.domain.port.out.ClientBankOutPort;
import com.pe.products.domain.port.out.PassiveProductRepositoryOutPort;
import com.pe.products.infraestructure.adapter.out.external.bank.dto.ClientBankDto;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class PassiveProductServiceTest {

	@Mock
	private PassiveProductRepositoryOutPort repositoryOutPort;

	@Mock
	private ClientBankOutPort clientBankOutPort;

	@Mock
	private CreditCardUseCase creditCardUseCase;

	@InjectMocks
	private PassiveProductService service;

	@Test
	void findByNumberDebitCardDelegatesToRepositoryOutputPort() {
		// Given
		PassiveProduct product = PassiveProduct.builder()
				.numberDebitCard("1234567890123456")
				.accountNumber("123456")
				.build();
		when(repositoryOutPort.findByNumberDebitCard("1234567890123456")).thenReturn(Mono.just(product));

		// When & Then
		StepVerifier.create(service.findByNumberDebitCard("1234567890123456"))
				.expectNext(product)
				.verifyComplete();

		verify(repositoryOutPort).findByNumberDebitCard("1234567890123456");
		verifyNoInteractions(clientBankOutPort, creditCardUseCase);
	}

	@Test
	void findByNumberDocumentClientDelegatesToRepositoryOutputPort() {
		// Given
		PassiveProduct product = PassiveProduct.builder()
				.numberDocumentClient("123")
				.accountNumber("456")
				.build();
		when(clientBankOutPort.findByNumberDocument("123"))
				.thenReturn(Mono.just(new ClientBankDto(null, "P", "123", null, null, null)));
		when(repositoryOutPort.findByNumberDocumentClient("123")).thenReturn(Flux.just(product));

		// When & Then
		StepVerifier.create(service.findByNumberDocumentClient("123"))
				.expectNext(product)
				.verifyComplete();

		verify(clientBankOutPort).findByNumberDocument("123");
		verify(repositoryOutPort).findByNumberDocumentClient("123");
		verifyNoInteractions(creditCardUseCase);
	}
}

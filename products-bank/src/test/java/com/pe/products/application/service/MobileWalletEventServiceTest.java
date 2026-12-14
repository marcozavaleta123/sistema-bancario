package com.pe.products.application.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.port.out.MobileWalletRepositoryOutPort;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class MobileWalletEventServiceTest {

	@Mock
	private MobileWalletRepositoryOutPort repositoryOutPort;

	@InjectMocks
	private MobileWalletEventService service;

	@Test
	void consumePersistsWalletThroughOutputPort() {
		// Given
		MobileWallet mobileWallet = MobileWallet.builder()
				.documentType("DNI")
				.numberDocument("12345678")
				.cellular("999111222")
				.imei("imei")
				.email("user@example.com")
				.build();
		when(repositoryOutPort.save(mobileWallet)).thenReturn(Mono.empty());

		// When & Then
		StepVerifier.create(service.consume(mobileWallet))
				.verifyComplete();

		verify(repositoryOutPort).save(mobileWallet);
	}
}

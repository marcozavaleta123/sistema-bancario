package com.pe.products.application.service;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.port.out.MobileWalletRepositoryOutPort;

import reactor.core.publisher.Mono;

class MobileWalletEventServiceTest {

	@Test
	void consumePersistsWalletThroughOutputPort() {
		MobileWalletRepositoryOutPort repositoryOutPort = mock(MobileWalletRepositoryOutPort.class);
		MobileWalletEventService service = new MobileWalletEventService(repositoryOutPort);
		MobileWallet mobileWallet = MobileWallet.builder()
				.documentType("DNI")
				.numberDocument("12345678")
				.cellular("999111222")
				.imei("imei")
				.email("user@example.com")
				.build();
		when(repositoryOutPort.save(mobileWallet)).thenReturn(Mono.empty());

		service.consume(mobileWallet).block();

		verify(repositoryOutPort).save(mobileWallet);
	}
}

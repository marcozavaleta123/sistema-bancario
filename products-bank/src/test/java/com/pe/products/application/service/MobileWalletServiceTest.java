package com.pe.products.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.model.MobileWalletRegistrationResult;
import com.pe.products.domain.port.out.MobileWalletRepositoryOutPort;
import com.pe.products.domain.port.out.WalletEventPublisherOutPort;

import reactor.core.publisher.Mono;

class MobileWalletServiceTest {
/**
	@Test
	void registerPublishesWalletThroughOutputPort() {
		WalletEventPublisherOutPort walletEventPublisherOutPort = mock(WalletEventPublisherOutPort.class);
		MobileWalletRepositoryOutPort mobileWalletRepositoryOutPort = mock(MobileWalletRepositoryOutPort.class);
		MobileWalletService service = new MobileWalletService(
				walletEventPublisherOutPort, mobileWalletRepositoryOutPort);
		MobileWallet mobileWallet = MobileWallet.builder()
				.documentType("DNI")
				.numberDocument("12345678")
				.firstName("Ana")
				.lastName("Perez")
				.cellular("999111222")
				.imei("imei")
				.email("user@example.com")
				.build();
		when(mobileWalletRepositoryOutPort.findByNumberDocument("12345678")).thenReturn(Mono.empty());
		when(mobileWalletRepositoryOutPort.findByCellular("999111222")).thenReturn(Mono.empty());
		when(walletEventPublisherOutPort.publish(mobileWallet))
				.thenReturn(Mono.just(new MobileWalletRegistrationResult(true, "Billetera registrada")));

		MobileWalletRegistrationResult result = service.register(mobileWallet).block();

		verify(walletEventPublisherOutPort).publish(mobileWallet);
		verify(mobileWalletRepositoryOutPort).findByNumberDocument("12345678");
		verify(mobileWalletRepositoryOutPort).findByCellular("999111222");
		assertEquals("Billetera registrada", result.message());
	}

	@Test
	void registerRejectsAnAlreadyRegisteredDocumentWithoutPublishingAgain() {
		WalletEventPublisherOutPort walletEventPublisherOutPort = mock(WalletEventPublisherOutPort.class);
		MobileWalletRepositoryOutPort mobileWalletRepositoryOutPort = mock(MobileWalletRepositoryOutPort.class);
		MobileWalletService service = new MobileWalletService(
				walletEventPublisherOutPort, mobileWalletRepositoryOutPort);
		MobileWallet mobileWallet = wallet();
		when(mobileWalletRepositoryOutPort.findByNumberDocument("12345678"))
				.thenReturn(Mono.just(wallet()));

		AppException exception = assertThrows(
				AppException.class, () -> service.register(mobileWallet).block());

		assertEquals("El número de documento ingresado ya se encuentra registrado", exception.getMessage());
		verify(walletEventPublisherOutPort, never()).publish(mobileWallet);
	}

	@Test
	void registerRejectsAnExistingDocumentWithDifferentWalletData() {
		WalletEventPublisherOutPort walletEventPublisherOutPort = mock(WalletEventPublisherOutPort.class);
		MobileWalletRepositoryOutPort mobileWalletRepositoryOutPort = mock(MobileWalletRepositoryOutPort.class);
		MobileWalletService service = new MobileWalletService(
				walletEventPublisherOutPort, mobileWalletRepositoryOutPort);
		MobileWallet requested = wallet();
		MobileWallet existing = MobileWallet.builder()
				.documentType("DNI")
				.numberDocument("12345678")
				.firstName("Ana")
				.lastName("Perez")
				.cellular("999222333")
				.imei("imei")
				.email("user@example.com")
				.build();
		when(mobileWalletRepositoryOutPort.findByNumberDocument("12345678"))
				.thenReturn(Mono.just(existing));

		AppException exception = assertThrows(
				AppException.class, () -> service.register(requested).block());

		assertEquals("El número de documento ingresado ya se encuentra registrado", exception.getMessage());
		verify(walletEventPublisherOutPort, never()).publish(requested);
	}

	@Test
	void findByCellularDelegatesToRepositoryOutputPort() {
		WalletEventPublisherOutPort walletEventPublisherOutPort = mock(WalletEventPublisherOutPort.class);
		MobileWalletRepositoryOutPort mobileWalletRepositoryOutPort = mock(MobileWalletRepositoryOutPort.class);
		MobileWalletService service = new MobileWalletService(
				walletEventPublisherOutPort, mobileWalletRepositoryOutPort);
		MobileWallet mobileWallet = MobileWallet.builder()
				.cellular("999111222")
				.build();
		when(mobileWalletRepositoryOutPort.findByCellular("999111222")).thenReturn(Mono.just(mobileWallet));

		MobileWallet result = service.findByCellular("999111222").block();

		assertEquals(mobileWallet, result);
		verify(mobileWalletRepositoryOutPort).findByCellular("999111222");
	}

	private static MobileWallet wallet() {
		return MobileWallet.builder()
				.documentType("DNI")
				.numberDocument("12345678")
				.firstName("Ana")
				.lastName("Perez")
				.cellular("999111222")
				.imei("imei")
				.email("user@example.com")
				.build();
	}**/
}

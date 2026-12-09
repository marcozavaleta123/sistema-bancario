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
import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.domain.port.in.MobileWalletUseCase;

import reactor.core.publisher.Mono;

class WalletPaymentValidationServiceTest {

	@Test
	void validateCompletesWhenSenderAndReceiverExist() {
		MobileWalletUseCase mobileWalletUseCase = mock(MobileWalletUseCase.class);
		WalletPaymentValidationService service = new WalletPaymentValidationService(mobileWalletUseCase);
		MobileWallet wallet = MobileWallet.builder().build();
		MobileWalletPayment payment = payment();
		when(mobileWalletUseCase.findByCellular("999111222")).thenReturn(Mono.just(wallet));
		when(mobileWalletUseCase.findByCellular("888111222")).thenReturn(Mono.just(wallet));

		service.validate(payment).block();

		verify(mobileWalletUseCase).findByCellular("999111222");
		verify(mobileWalletUseCase).findByCellular("888111222");
	}

	@Test
	void validateReturnsErrorWhenSenderDoesNotExist() {
		MobileWalletUseCase mobileWalletUseCase = mock(MobileWalletUseCase.class);
		WalletPaymentValidationService service = new WalletPaymentValidationService(mobileWalletUseCase);
		MobileWalletPayment payment = payment();
		when(mobileWalletUseCase.findByCellular("999111222")).thenReturn(Mono.empty());

		AppException exception = assertThrows(
				AppException.class, () -> service.validate(payment).block());

		assertEquals("El célular emisor no existe", exception.getMessage());
		verify(mobileWalletUseCase, never()).findByCellular("888111222");
	}

	@Test
	void validateReturnsErrorWhenReceiverDoesNotExist() {
		MobileWalletUseCase mobileWalletUseCase = mock(MobileWalletUseCase.class);
		WalletPaymentValidationService service = new WalletPaymentValidationService(mobileWalletUseCase);
		MobileWallet wallet = MobileWallet.builder().build();
		MobileWalletPayment payment = payment();
		when(mobileWalletUseCase.findByCellular("999111222")).thenReturn(Mono.just(wallet));
		when(mobileWalletUseCase.findByCellular("888111222")).thenReturn(Mono.empty());

		AppException exception = assertThrows(
				AppException.class, () -> service.validate(payment).block());

		assertEquals("El célular receptor no existe", exception.getMessage());
	}

	@Test
	void validateReturnsErrorWhenSenderAndReceiverAreTheSame() {
		MobileWalletUseCase mobileWalletUseCase = mock(MobileWalletUseCase.class);
		WalletPaymentValidationService service = new WalletPaymentValidationService(mobileWalletUseCase);
		MobileWalletPayment payment = MobileWalletPayment.builder()
				.cellular1("999111222")
				.cellular2("999111222")
				.build();

		AppException exception = assertThrows(
				AppException.class, () -> service.validate(payment).block());

		assertEquals("El celular emisor y receptor deben ser diferentes", exception.getMessage());
		verify(mobileWalletUseCase, never()).findByCellular("999111222");
	}

	private static MobileWalletPayment payment() {
		return MobileWalletPayment.builder()
				.cellular1("999111222")
				.cellular2("888111222")
				.build();
	}
}

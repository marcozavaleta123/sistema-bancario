package com.pe.products.application.service;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.domain.port.in.MobileWalletUseCase;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class WalletPaymentValidationServiceTest {

	@Mock
	private MobileWalletUseCase mobileWalletUseCase;

	@InjectMocks
	private WalletPaymentValidationService service;
	
	private static MobileWalletPayment payment() {
		return MobileWalletPayment.builder()
				.cellular1("999111222")
				.cellular2("888111222")
				.build();
	}

	@Test
	void validateCompletesWhenSenderAndReceiverExist() {
		// Given
		MobileWallet wallet = MobileWallet.builder().build();
		MobileWalletPayment payment = payment();
		when(mobileWalletUseCase.findByCellular("999111222")).thenReturn(Mono.just(wallet));
		when(mobileWalletUseCase.findByCellular("888111222")).thenReturn(Mono.just(wallet));

		// When & Then
		StepVerifier.create(service.validate(payment))
				.verifyComplete();

		verify(mobileWalletUseCase).findByCellular("999111222");
		verify(mobileWalletUseCase).findByCellular("888111222");
	}

	@Test
	void validateReturnsErrorWhenSenderDoesNotExist() {
		// Given
		MobileWalletPayment payment = payment();
		when(mobileWalletUseCase.findByCellular("999111222")).thenReturn(Mono.empty());

		// When & Then
		StepVerifier.create(service.validate(payment))
				.expectErrorMatches(throwable -> throwable instanceof AppException
						&& "El célular emisor no existe".equals(throwable.getMessage()))
				.verify();

		verify(mobileWalletUseCase, never()).findByCellular("888111222");
	}

	@Test
	void validateReturnsErrorWhenReceiverDoesNotExist() {
		// Given
		MobileWallet wallet = MobileWallet.builder().build();
		MobileWalletPayment payment = payment();
		when(mobileWalletUseCase.findByCellular("999111222")).thenReturn(Mono.just(wallet));
		when(mobileWalletUseCase.findByCellular("888111222")).thenReturn(Mono.empty());

		// When & Then
		StepVerifier.create(service.validate(payment))
				.expectErrorMatches(throwable -> throwable instanceof AppException
						&& "El célular receptor no existe".equals(throwable.getMessage()))
				.verify();

		verify(mobileWalletUseCase).findByCellular("999111222");
		verify(mobileWalletUseCase).findByCellular("888111222");
	}

	@Test
	void validateReturnsErrorWhenSenderAndReceiverAreTheSame() {
		// Given
		MobileWalletPayment payment = MobileWalletPayment.builder()
				.cellular1("999111222")
				.cellular2("999111222")
				.build();

		// When & Then
		StepVerifier.create(service.validate(payment))
				.expectErrorMatches(throwable -> throwable instanceof AppException
						&& "El celular emisor y receptor deben ser diferentes".equals(throwable.getMessage()))
				.verify();

		verifyNoInteractions(mobileWalletUseCase);
	}

}

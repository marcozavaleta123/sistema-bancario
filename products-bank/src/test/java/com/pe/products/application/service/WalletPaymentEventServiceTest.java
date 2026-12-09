package com.pe.products.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.domain.port.in.MobileWalletUseCase;
import com.pe.products.domain.port.out.WalletPaymentRepositoryOutPort;

import reactor.core.publisher.Mono;

class WalletPaymentEventServiceTest {
/**
	@Test
	void consumePersistsPaymentThroughOutputPort() {
		WalletPaymentRepositoryOutPort repositoryOutPort = mock(WalletPaymentRepositoryOutPort.class);
		MobileWalletUseCase mobileWalletUseCase = mock(MobileWalletUseCase.class);
		WalletPaymentEventService service = new WalletPaymentEventService(repositoryOutPort, mobileWalletUseCase);
		MobileWalletPayment walletPayment = MobileWalletPayment.builder()
				.cellular1("999111222")
				.cellular2("888111222")
				.amount(new BigDecimal("25.50"))
				.description("transfer")
				.build();
		when(mobileWalletUseCase.findByCellular("999111222"))
				.thenReturn(Mono.just(wallet("999111222", "100.00")));
		when(mobileWalletUseCase.findByCellular("888111222"))
				.thenReturn(Mono.just(wallet("888111222", "50.00")));
		when(mobileWalletUseCase.updateBalance("999111222", new BigDecimal("74.50")))
				.thenReturn(Mono.just(1L));
		when(mobileWalletUseCase.updateBalance("888111222", new BigDecimal("75.50")))
				.thenReturn(Mono.just(1L));
		when(repositoryOutPort.save(walletPayment)).thenReturn(Mono.empty());

		service.consume(walletPayment).block();

		verify(mobileWalletUseCase).findByCellular("999111222");
		verify(mobileWalletUseCase).findByCellular("888111222");
		verify(mobileWalletUseCase).updateBalance("999111222", new BigDecimal("74.50"));
		verify(mobileWalletUseCase).updateBalance("888111222", new BigDecimal("75.50"));
		verify(repositoryOutPort).save(walletPayment);
	}

	@Test
	void consumeReturnsInsufficientBalanceErrorWithoutSavingPayment() {
		WalletPaymentRepositoryOutPort repositoryOutPort = mock(WalletPaymentRepositoryOutPort.class);
		MobileWalletUseCase mobileWalletUseCase = mock(MobileWalletUseCase.class);
		WalletPaymentEventService service = new WalletPaymentEventService(repositoryOutPort, mobileWalletUseCase);
		MobileWalletPayment walletPayment = payment();
		when(mobileWalletUseCase.findByCellular("999111222"))
				.thenReturn(Mono.just(wallet("999111222", "10.00")));
		when(mobileWalletUseCase.findByCellular("888111222"))
				.thenReturn(Mono.just(wallet("888111222", "50.00")));

		AppException exception = assertThrows(
				AppException.class, () -> service.consume(walletPayment).block());

		assertEquals("No tienes suficiente saldo para esta transferencia", exception.getMessage());
		verify(mobileWalletUseCase, never()).updateBalance(anyString(), any(BigDecimal.class));
		verify(repositoryOutPort, never()).save(walletPayment);
	}

	@Test
	void consumePropagatesRepositorySaveFailure() {
		WalletPaymentRepositoryOutPort repositoryOutPort = mock(WalletPaymentRepositoryOutPort.class);
		MobileWalletUseCase mobileWalletUseCase = mock(MobileWalletUseCase.class);
		WalletPaymentEventService service = new WalletPaymentEventService(repositoryOutPort, mobileWalletUseCase);
		MobileWalletPayment walletPayment = payment();
		when(mobileWalletUseCase.findByCellular("999111222"))
				.thenReturn(Mono.just(wallet("999111222", "100.00")));
		when(mobileWalletUseCase.findByCellular("888111222"))
				.thenReturn(Mono.just(wallet("888111222", "50.00")));
		when(mobileWalletUseCase.updateBalance("999111222", new BigDecimal("74.50")))
				.thenReturn(Mono.just(1L));
		when(mobileWalletUseCase.updateBalance("888111222", new BigDecimal("75.50")))
				.thenReturn(Mono.just(1L));
		when(repositoryOutPort.save(walletPayment))
				.thenReturn(Mono.error(new IllegalStateException("MongoDB unavailable")));

		IllegalStateException exception = assertThrows(
				IllegalStateException.class, () -> service.consume(walletPayment).block());

		assertEquals("MongoDB unavailable", exception.getMessage());
	}

	private static MobileWalletPayment payment() {
		return MobileWalletPayment.builder()
				.cellular1("999111222")
				.cellular2("888111222")
				.amount(new BigDecimal("25.50"))
				.description("transfer")
				.build();
	}

	private static MobileWallet wallet(String cellular, String balance) {
		return MobileWallet.builder()
				.cellular(cellular)
				.balance(new BigDecimal(balance))
				.build();
	}**/
}

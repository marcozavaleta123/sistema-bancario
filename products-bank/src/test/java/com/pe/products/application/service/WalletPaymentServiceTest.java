package com.pe.products.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.domain.model.WalletPaymentResult;
import com.pe.products.domain.port.out.WalletPaymentEventPublisherOutPort;

import reactor.core.publisher.Mono;

class WalletPaymentServiceTest {
/**
	@Test
	void registerPublishesPaymentThroughOutputPort() {
		WalletPaymentEventPublisherOutPort publisher = mock(WalletPaymentEventPublisherOutPort.class);
		WalletPaymentValidationService validationService = mock(WalletPaymentValidationService.class);
		WalletPaymentService service = new WalletPaymentService(publisher, validationService);
		MobileWalletPayment walletPayment = MobileWalletPayment.builder()
				.cellular1("999111222")
				.cellular2("888111222")
				.amount(new BigDecimal("25.50"))
				.description("transfer")
				.build();
		when(validationService.validate(walletPayment)).thenReturn(Mono.empty());
		when(publisher.publish(walletPayment))
				.thenReturn(Mono.just(new WalletPaymentResult(
						WalletPaymentResult.Status.SAVED, "El pago se registró correctamente")));

		WalletPaymentResult result = service.register(walletPayment).block();

		verify(validationService).validate(walletPayment);
		verify(publisher).publish(walletPayment);
		assertEquals("El pago se registró correctamente", result.message());
	}

	@Test
	void registerReturnsSenderValidationErrorWithoutPublishing() {
		WalletPaymentEventPublisherOutPort publisher = mock(WalletPaymentEventPublisherOutPort.class);
		WalletPaymentValidationService validationService = mock(WalletPaymentValidationService.class);
		WalletPaymentService service = new WalletPaymentService(publisher, validationService);
		MobileWalletPayment walletPayment = MobileWalletPayment.builder()
				.cellular1("999111222")
				.cellular2("888111222")
				.build();
		when(validationService.validate(walletPayment))
				.thenReturn(Mono.error(new AppException("El célular emisor no existe")));

		AppException exception = assertThrows(
				AppException.class, () -> service.register(walletPayment).block());

		assertEquals("El célular emisor no existe", exception.getMessage());
		verify(validationService).validate(walletPayment);
		verify(publisher, never()).publish(any(MobileWalletPayment.class));
	}

	@Test
	void registerReturnsReceiverValidationErrorWithoutPublishing() {
		WalletPaymentEventPublisherOutPort publisher = mock(WalletPaymentEventPublisherOutPort.class);
		WalletPaymentValidationService validationService = mock(WalletPaymentValidationService.class);
		WalletPaymentService service = new WalletPaymentService(publisher, validationService);
		MobileWalletPayment walletPayment = MobileWalletPayment.builder()
				.cellular1("999111222")
				.cellular2("888111222")
				.build();
		when(validationService.validate(walletPayment))
				.thenReturn(Mono.error(new AppException("El célular receptor no existe")));

		AppException exception = assertThrows(
				AppException.class, () -> service.register(walletPayment).block());

		assertEquals("El célular receptor no existe", exception.getMessage());
		verify(validationService).validate(walletPayment);
		verify(publisher, never()).publish(any(MobileWalletPayment.class));
	}**/
}

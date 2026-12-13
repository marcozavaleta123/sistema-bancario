package com.pe.products.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.pe.products.domain.model.CreditCard;
import com.pe.products.domain.port.out.ClientBankOutPort;
import com.pe.products.domain.port.out.CreditCardOutPort;
import com.pe.products.infraestructure.adapter.out.external.bank.dto.ClientBankDto;

import reactor.core.publisher.Mono;

class CreditCardServiceTest {

	@Test
	void createUsesClientTypeAndReturnsSavedCardNumber() {
		CreditCardOutPort creditCardOutPort = mock(CreditCardOutPort.class);
		ClientBankOutPort clientBankOutPort = mock(ClientBankOutPort.class);
		CreditCardService service = new CreditCardService(creditCardOutPort, clientBankOutPort);
		CreditCard creditCard = CreditCard.builder()
				.numberDocumentClient("12345678")
				.limitCreditCard(new BigDecimal("5000"))
				.build();
		when(clientBankOutPort.findByNumberDocument("12345678"))
				.thenReturn(Mono.just(new ClientBankDto(null, "PY", "12345678", null, null, null)));
		when(creditCardOutPort.save(creditCard)).thenReturn(Mono.just(CreditCard.builder()
				.numberCreditCard("987654321")
				.build()));

		String result = service.create(creditCard).block();

		ArgumentCaptor<CreditCard> creditCardCaptor = ArgumentCaptor.forClass(CreditCard.class);
		verify(creditCardOutPort).save(creditCardCaptor.capture());
		assertEquals("PY", creditCardCaptor.getValue().getCreditType());
		assertEquals("Se creó la tarjeta de crédito solicitada y se le asignó el código: 987654321", result);
	}

	@Test
	void createDoesNotSaveCardWhenClientLookupFails() {
		CreditCardOutPort creditCardOutPort = mock(CreditCardOutPort.class);
		ClientBankOutPort clientBankOutPort = mock(ClientBankOutPort.class);
		CreditCardService service = new CreditCardService(creditCardOutPort, clientBankOutPort);
		CreditCard creditCard = CreditCard.builder()
				.numberDocumentClient("12345678")
				.build();
		IllegalStateException expected = new IllegalStateException("Client service unavailable");
		when(clientBankOutPort.findByNumberDocument("12345678")).thenReturn(Mono.error(expected));

		IllegalStateException actual = assertThrows(
				IllegalStateException.class, () -> service.create(creditCard).block());

		assertSame(expected, actual);
		verify(creditCardOutPort, never()).save(any(CreditCard.class));
	}

	@Test
	void updateConsumerCreditCardDelegatesToOutputPort() {
		CreditCardOutPort creditCardOutPort = mock(CreditCardOutPort.class);
		CreditCardService service = new CreditCardService(creditCardOutPort, mock(ClientBankOutPort.class));
		BigDecimal consumerCurrent = new BigDecimal("125.50");
		when(creditCardOutPort.updateConsumerCreditCard("987654321", consumerCurrent))
				.thenReturn(Mono.just(1L));

		Long updatedCount = service.updateConsumerCreditCard("987654321", consumerCurrent).block();

		assertEquals(1L, updatedCount);
		verify(creditCardOutPort).updateConsumerCreditCard("987654321", consumerCurrent);
	}
}

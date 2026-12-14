package com.pe.products.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.products.domain.model.CreditCard;
import com.pe.products.domain.port.out.ClientBankOutPort;
import com.pe.products.domain.port.out.CreditCardOutPort;
import com.pe.products.infraestructure.adapter.out.external.bank.dto.ClientBankDto;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class CreditCardServiceTest {

	@Mock
	private CreditCardOutPort creditCardOutPort;

	@Mock
	private ClientBankOutPort clientBankOutPort;

	@InjectMocks
	private CreditCardService service;

	@Captor
	private ArgumentCaptor<CreditCard> creditCardCaptor;

	@Test
	void createUsesClientTypeAndReturnsSavedCardNumber() {
		CreditCard creditCard = CreditCard.builder()
				.numberDocumentClient("12345678")
				.limitCreditCard(new BigDecimal("5000"))
				.build();
		when(clientBankOutPort.findByNumberDocument("12345678"))
				.thenReturn(Mono.just(new ClientBankDto(null, "PY", "12345678", null, null, null)));
		when(creditCardOutPort.save(creditCard)).thenReturn(Mono.just(CreditCard.builder()
				.numberCreditCard("987654321")
				.build()));

		StepVerifier.create(service.create(creditCard))
				.expectNext("Se creó la tarjeta de crédito solicitada y se le asignó el código: 987654321")
				.verifyComplete();

		verify(creditCardOutPort).save(creditCardCaptor.capture());
		assertEquals("PY", creditCardCaptor.getValue().getCreditType());
	}

	@Test
	void createDoesNotSaveCardWhenClientLookupFails() {
		CreditCard creditCard = CreditCard.builder()
				.numberDocumentClient("12345678")
				.build();
		IllegalStateException expected = new IllegalStateException("Client service unavailable");
		when(clientBankOutPort.findByNumberDocument("12345678")).thenReturn(Mono.error(expected));

		StepVerifier.create(service.create(creditCard))
				.expectErrorSatisfies(actual -> assertSame(expected, actual))
				.verify();

		verify(creditCardOutPort, never()).save(any(CreditCard.class));
	}

	@Test
	void updateConsumerCreditCardDelegatesToOutputPort() {
		BigDecimal consumerCurrent = new BigDecimal("125.50");
		when(creditCardOutPort.updateConsumerCreditCard("987654321", consumerCurrent))
				.thenReturn(Mono.just(1L));

		StepVerifier.create(service.updateConsumerCreditCard("987654321", consumerCurrent))
				.expectNext(1L)
				.verifyComplete();

		verify(creditCardOutPort).updateConsumerCreditCard("987654321", consumerCurrent);
	}
}

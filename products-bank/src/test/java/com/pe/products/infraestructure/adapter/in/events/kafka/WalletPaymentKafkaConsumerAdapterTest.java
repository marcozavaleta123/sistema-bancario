package com.pe.products.infraestructure.adapter.in.events.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.domain.port.in.ConsumeWalletPaymentUseCase;
import com.pe.products.infraestructure.adapter.in.events.kafka.consumer.WalletPaymentKafkaConsumerAdapter;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.WalletPaymentKafkaEvent;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.WalletPaymentKafkaReply;

import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

class WalletPaymentKafkaConsumerAdapterTest {
/**
	@Test
	void consumeRepliesSuccessOnlyAfterUseCaseCompletes() throws Exception {
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		ConsumeWalletPaymentUseCase useCase = mock(ConsumeWalletPaymentUseCase.class);
		WalletPaymentKafkaConsumerAdapter adapter = new WalletPaymentKafkaConsumerAdapter(objectMapper, useCase);
		String payload = "payment-json";
		WalletPaymentKafkaEvent event = new WalletPaymentKafkaEvent();
		event.setCellular1("999111222");
		event.setCellular2("888111222");
		when(objectMapper.readValue(payload, WalletPaymentKafkaEvent.class)).thenReturn(event);
		when(useCase.consume(any(MobileWalletPayment.class))).thenReturn(Mono.empty());
		when(objectMapper.writeValueAsString(any(WalletPaymentKafkaReply.class)))
				.thenAnswer(invocation -> {
					WalletPaymentKafkaReply reply = invocation.getArgument(0);
					return reply.getStatus() + "|" + reply.getMessage();
				});
		ConsumerRecord<Long, String> record = new ConsumerRecord<>("topic-pay-wallet", 0, 1L, 10L, payload);

		String response = adapter.consume(record);

		assertEquals("SAVED|El pago se registró correctamente", response);
		verify(useCase).consume(any(MobileWalletPayment.class));
	}

	@Test
	void consumeRepliesFailureWhenPersistenceFails() throws Exception {
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		ConsumeWalletPaymentUseCase useCase = mock(ConsumeWalletPaymentUseCase.class);
		WalletPaymentKafkaConsumerAdapter adapter = new WalletPaymentKafkaConsumerAdapter(objectMapper, useCase);
		String payload = "payment-json";
		when(objectMapper.readValue(eq(payload), eq(WalletPaymentKafkaEvent.class)))
				.thenReturn(new WalletPaymentKafkaEvent());
		when(useCase.consume(any(MobileWalletPayment.class)))
				.thenReturn(Mono.error(new IllegalStateException("MongoDB unavailable")));
		when(objectMapper.writeValueAsString(any(WalletPaymentKafkaReply.class)))
				.thenAnswer(invocation -> {
					WalletPaymentKafkaReply reply = invocation.getArgument(0);
					return reply.getStatus() + "|" + reply.getMessage();
				});
		ConsumerRecord<Long, String> record = new ConsumerRecord<>("topic-pay-wallet", 0, 1L, 10L, payload);

		String response = adapter.consume(record);

		assertEquals("PROCESSING_ERROR|No se pudo registrar el pago en la base de datos", response);
	}

	@Test
	void consumeRepliesValidationFailureWhenUseCaseRejectsPayment() throws Exception {
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		ConsumeWalletPaymentUseCase useCase = mock(ConsumeWalletPaymentUseCase.class);
		WalletPaymentKafkaConsumerAdapter adapter = new WalletPaymentKafkaConsumerAdapter(objectMapper, useCase);
		String payload = "payment-json";
		when(objectMapper.readValue(eq(payload), eq(WalletPaymentKafkaEvent.class)))
				.thenReturn(new WalletPaymentKafkaEvent());
		when(useCase.consume(any(MobileWalletPayment.class)))
				.thenReturn(Mono.error(new AppException("El celular no existe")));
		when(objectMapper.writeValueAsString(any(WalletPaymentKafkaReply.class)))
				.thenAnswer(invocation -> {
					WalletPaymentKafkaReply reply = invocation.getArgument(0);
					return reply.getStatus() + "|" + reply.getMessage();
				});
		ConsumerRecord<Long, String> record = new ConsumerRecord<>("topic-pay-wallet", 0, 1L, 10L, payload);

		String response = adapter.consume(record);

		assertEquals("VALIDATION_ERROR|El celular no existe", response);
	}**/
}

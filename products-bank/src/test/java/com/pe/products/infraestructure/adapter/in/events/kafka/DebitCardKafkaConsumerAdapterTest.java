package com.pe.products.infraestructure.adapter.in.events.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import com.pe.products.domain.model.DebitCard;
import com.pe.products.domain.model.DebitCardRegistrationResult;
import com.pe.products.domain.port.in.ConsumeDebitCardEventUseCase;
import com.pe.products.infraestructure.adapter.in.events.kafka.consumer.DebitCardKafkaConsumerAdapter;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.DebitCardKafkaEvent;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.DebitCardKafkaReply;

import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

class DebitCardKafkaConsumerAdapterTest {

	@Test
	void consumePersistsTheCardAndRepliesAfterSave() throws Exception {
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		ConsumeDebitCardEventUseCase useCase = mock(ConsumeDebitCardEventUseCase.class);
		DebitCardKafkaConsumerAdapter adapter = new DebitCardKafkaConsumerAdapter(objectMapper, useCase);
		DebitCardKafkaEvent event = new DebitCardKafkaEvent();
		event.setNumberDocumentClient("123");
		event.setAccountNumber("123456");
		event.setNumberDebitCard("1234567890123456");
		when(objectMapper.readValue("event", DebitCardKafkaEvent.class)).thenReturn(event);
		when(useCase.consume(any(DebitCard.class)))
				.thenReturn(Mono.just(DebitCardRegistrationResult.Status.REGISTERED));
		when(objectMapper.writeValueAsString(any(DebitCardKafkaReply.class)))
				.thenAnswer(invocation -> {
					DebitCardKafkaReply reply = invocation.getArgument(0);
					return reply.getStatus().name() + "|" + reply.getMessage();
				});
		ConsumerRecord<Long, String> record = new ConsumerRecord<>("topic-debit-card", 0, 1L, 10L, "event");

		String reply = adapter.consume(record);

		assertEquals("REGISTERED|La tarjeta de débito se registró correctamente", reply);
		verify(useCase).consume(any(DebitCard.class));
	}

	@Test
	void consumeRepliesAccountNotFoundWhenNoPassiveProductWasUpdated() throws Exception {
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		ConsumeDebitCardEventUseCase useCase = mock(ConsumeDebitCardEventUseCase.class);
		DebitCardKafkaConsumerAdapter adapter = new DebitCardKafkaConsumerAdapter(objectMapper, useCase);
		when(objectMapper.readValue("event", DebitCardKafkaEvent.class)).thenReturn(new DebitCardKafkaEvent());
		when(useCase.consume(any(DebitCard.class)))
				.thenReturn(Mono.just(DebitCardRegistrationResult.Status.ACCOUNT_NOT_FOUND));
		when(objectMapper.writeValueAsString(any(DebitCardKafkaReply.class)))
				.thenAnswer(invocation -> {
					DebitCardKafkaReply reply = invocation.getArgument(0);
					return reply.getStatus().name();
				});
		ConsumerRecord<Long, String> record = new ConsumerRecord<>("topic-debit-card", 0, 1L, 10L, "event");

		String reply = adapter.consume(record);

		assertEquals("ACCOUNT_NOT_FOUND", reply);
	}

	@Test
	void consumeRepliesConflictWhenAccountAlreadyHasDebitCard() throws Exception {
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		ConsumeDebitCardEventUseCase useCase = mock(ConsumeDebitCardEventUseCase.class);
		DebitCardKafkaConsumerAdapter adapter = new DebitCardKafkaConsumerAdapter(objectMapper, useCase);
		when(objectMapper.readValue("event", DebitCardKafkaEvent.class)).thenReturn(new DebitCardKafkaEvent());
		when(useCase.consume(any(DebitCard.class)))
				.thenReturn(Mono.just(DebitCardRegistrationResult.Status.ALREADY_EXISTS));
		when(objectMapper.writeValueAsString(any(DebitCardKafkaReply.class)))
				.thenAnswer(invocation -> {
					DebitCardKafkaReply reply = invocation.getArgument(0);
					return reply.getStatus().name() + "|" + reply.getMessage();
				});
		ConsumerRecord<Long, String> record = new ConsumerRecord<>("topic-debit-card", 0, 1L, 10L, "event");

		String reply = adapter.consume(record);

		assertEquals("ALREADY_EXISTS|La cuenta ya tiene una tarjeta de débito asociada", reply);
	}
}

package com.pe.products.infraestructure.adapter.in.events.kafka;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.domain.model.MovementDebitCardResult;
import com.pe.products.domain.port.in.ConsumeMovementDebitCardUseCase;
import com.pe.products.infraestructure.adapter.in.events.kafka.consumer.MovementDebitCardKafkaConsumerAdapter;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MovementDebitCardKafkaEvent;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MovementDebitCardKafkaReply;

import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

class MovementDebitCardKafkaConsumerAdapterTest {

	@Test
	void consumePersistsMovementBeforeSendingSuccessReply() throws Exception {
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		ConsumeMovementDebitCardUseCase useCase = mock(ConsumeMovementDebitCardUseCase.class);
		MovementDebitCardKafkaConsumerAdapter adapter =
				new MovementDebitCardKafkaConsumerAdapter(objectMapper, useCase);
		MovementDebitCardKafkaEvent event = new MovementDebitCardKafkaEvent();
		event.setNumberDebitCard("123");
		event.setTypeMovement("R");
		event.setAmount(new java.math.BigDecimal("10"));
		event.setDescription("abc");
		when(objectMapper.readValue("movement-json", MovementDebitCardKafkaEvent.class)).thenReturn(event);
		when(useCase.consume(any(MovementDebitCard.class))).thenReturn(Mono.empty());
		when(objectMapper.writeValueAsString(any(MovementDebitCardKafkaReply.class)))
				.thenAnswer(invocation -> {
					MovementDebitCardKafkaReply reply = invocation.getArgument(0);
					return reply.getStatus().name() + "|" + reply.getMessage();
				});
		ConsumerRecord<Long, String> record =
				new ConsumerRecord<>("topic-movement-debit-card", 0, 1L, 10L, "movement-json");

		String reply = adapter.consume(record);

		org.junit.jupiter.api.Assertions.assertEquals(
				"SAVED|El movimiento de la tarjeta de débito se registró correctamente", reply);
		org.mockito.ArgumentCaptor<MovementDebitCard> movementCaptor =
				org.mockito.ArgumentCaptor.forClass(MovementDebitCard.class);
		verify(useCase).consume(movementCaptor.capture());
		org.junit.jupiter.api.Assertions.assertEquals("R", movementCaptor.getValue().getTypeMovement());
	}

	@Test
	void consumeRepliesFailureWhenPersistenceFails() throws Exception {
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		ConsumeMovementDebitCardUseCase useCase = mock(ConsumeMovementDebitCardUseCase.class);
		MovementDebitCardKafkaConsumerAdapter adapter =
				new MovementDebitCardKafkaConsumerAdapter(objectMapper, useCase);
		when(objectMapper.readValue("movement-json", MovementDebitCardKafkaEvent.class))
				.thenReturn(new MovementDebitCardKafkaEvent());
		when(useCase.consume(any(MovementDebitCard.class)))
				.thenReturn(Mono.error(new IllegalStateException("MongoDB unavailable")));
		when(objectMapper.writeValueAsString(any(MovementDebitCardKafkaReply.class)))
				.thenAnswer(invocation -> {
					MovementDebitCardKafkaReply reply = invocation.getArgument(0);
					return reply.getStatus().name();
				});
		ConsumerRecord<Long, String> record =
				new ConsumerRecord<>("topic-movement-debit-card", 0, 1L, 10L, "movement-json");

		org.junit.jupiter.api.Assertions.assertEquals("PROCESSING_ERROR", adapter.consume(record));
	}
}

package com.pe.products.infraestructure.adapter.in.events.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.domain.port.in.ConsumeMovementDebitCardUseCase;
import com.pe.products.infraestructure.adapter.in.events.kafka.consumer.MovementDebitCardKafkaConsumerAdapter;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MovementDebitCardKafkaEvent;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MovementDebitCardKafkaReply;

import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class MovementDebitCardKafkaConsumerAdapterTest {

	@Mock
	private ObjectMapper objectMapper;

	@Mock
	private ConsumeMovementDebitCardUseCase useCase;

	@InjectMocks
	private MovementDebitCardKafkaConsumerAdapter adapter;

	@Captor
	private ArgumentCaptor<MovementDebitCard> movementCaptor;

	@BeforeEach
	void setUp() throws Exception {
		when(objectMapper.writeValueAsString(any(MovementDebitCardKafkaReply.class)))
				.thenAnswer(invocation -> {
					MovementDebitCardKafkaReply reply = invocation.getArgument(0);
					return reply.getStatus().name() + "|" + reply.getMessage();
				});
	}

	@Test
	void consumePersistsMovementBeforeSendingSuccessReply() throws Exception {
		// Given
		MovementDebitCardKafkaEvent event = new MovementDebitCardKafkaEvent();
		event.setNumberDebitCard("123");
		event.setTypeMovement("R");
		event.setAmount(new BigDecimal("10"));
		event.setDescription("abc");
		when(objectMapper.readValue("movement-json", MovementDebitCardKafkaEvent.class)).thenReturn(event);
		when(useCase.consume(any(MovementDebitCard.class))).thenReturn(Mono.empty());

		// When
		String reply = adapter.consume(kafkaRecord("movement-json"));

		// Then
		assertEquals("SAVED|El movimiento de la tarjeta de débito se registró correctamente", reply);
		verify(useCase).consume(movementCaptor.capture());

		MovementDebitCard captured = movementCaptor.getValue();
		assertEquals("123", captured.getNumberDebitCard());
		assertEquals("R", captured.getTypeMovement());
		assertEquals(new BigDecimal("10"), captured.getAmount());
		assertEquals("abc", captured.getDescription());
	}

	@Test
	void consumeRepliesFailureWhenPersistenceFails() throws Exception {
		// Given
		when(objectMapper.readValue("movement-json", MovementDebitCardKafkaEvent.class))
				.thenReturn(new MovementDebitCardKafkaEvent());
		when(useCase.consume(any(MovementDebitCard.class)))
				.thenReturn(Mono.error(new IllegalStateException("MongoDB unavailable")));

		// When
		String reply = adapter.consume(kafkaRecord("movement-json"));

		// Then
		assertEquals("PROCESSING_ERROR|No se pudo registrar el movimiento de la tarjeta de débito", reply); // Ajusta el mensaje si difiere en tu adaptador
	}

	private static ConsumerRecord<Long, String> kafkaRecord(String payload) {
		return new ConsumerRecord<>("topic-movement-debit-card", 0, 1L, 10L, payload);
	}
}

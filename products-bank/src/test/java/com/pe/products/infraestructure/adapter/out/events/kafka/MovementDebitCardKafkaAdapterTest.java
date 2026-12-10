package com.pe.products.infraestructure.adapter.out.events.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.requestreply.RequestReplyFuture;

import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.domain.model.MovementDebitCardResult;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MovementDebitCardKafkaEvent;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MovementDebitCardKafkaReply;
import com.pe.products.infraestructure.adapter.out.events.kafka.producer.MovementDebitCardKafkaAdapter;

import tools.jackson.databind.ObjectMapper;

class MovementDebitCardKafkaAdapterTest {

	@Test
	void publishSendsMovementAndMapsPersistenceReply() throws Exception {
		@SuppressWarnings("unchecked")
		ReplyingKafkaTemplate<Long, String, String> replyingTemplate = mock(ReplyingKafkaTemplate.class);
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		Duration timeout = Duration.ofSeconds(15);
		MovementDebitCardKafkaAdapter adapter =
				new MovementDebitCardKafkaAdapter(
						replyingTemplate, objectMapper, "topic-movement-debit-card", timeout);
		MovementDebitCard movement = MovementDebitCard.builder()
				.numberDebitCard("123")
				.typeMovement("R")
				.amount(new java.math.BigDecimal("10"))
				.description("abc")
				.build();
		when(objectMapper.writeValueAsString(any(MovementDebitCardKafkaEvent.class))).thenReturn("movement-json");
		when(objectMapper.readValue("reply-json", MovementDebitCardKafkaReply.class))
				.thenReturn(new MovementDebitCardKafkaReply(
						MovementDebitCardResult.Status.SAVED, "Movimiento guardado"));
		RequestReplyFuture<Long, String, String> replyFuture = new RequestReplyFuture<>();
		replyFuture.complete(new ConsumerRecord<>("topic-response", 0, 1L, 10L, "reply-json"));
		when(replyingTemplate.sendAndReceive(any(ProducerRecord.class), eq(timeout))).thenReturn(replyFuture);

		MovementDebitCardResult result = adapter.publish(movement).block();

		assertEquals(MovementDebitCardResult.Status.SAVED, result.status());
		assertEquals("Movimiento guardado", result.message());
		ArgumentCaptor<ProducerRecord> requestCaptor = ArgumentCaptor.forClass(ProducerRecord.class);
		verify(replyingTemplate).sendAndReceive(requestCaptor.capture(), eq(timeout));
		assertEquals("topic-movement-debit-card", requestCaptor.getValue().topic());
		assertEquals("movement-json", requestCaptor.getValue().value());
	}
}

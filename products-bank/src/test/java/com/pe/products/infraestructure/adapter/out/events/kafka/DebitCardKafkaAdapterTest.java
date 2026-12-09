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

import com.pe.products.domain.model.DebitCard;
import com.pe.products.domain.model.DebitCardRegistrationResult;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.DebitCardKafkaEvent;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.DebitCardKafkaReply;
import com.pe.products.infraestructure.adapter.out.events.kafka.producer.DebitCardKafkaAdapter;

import tools.jackson.databind.ObjectMapper;

class DebitCardKafkaAdapterTest {

	@Test
	void publishSendsToDebitCardTopicAndMapsReply() throws Exception {
		ReplyingKafkaTemplate<Long, String, String> replyingTemplate = mockReplyingTemplate();
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		DebitCardKafkaAdapter adapter = new DebitCardKafkaAdapter(
				replyingTemplate, objectMapper, "topic-debit-card", Duration.ofSeconds(15));
		DebitCard debitCard = DebitCard.builder()
				.numberDocumentClient("123")
				.accountNumber("123456")
				.numberDebitCard("1234567890123456")
				.build();
		when(objectMapper.writeValueAsString(any(DebitCardKafkaEvent.class))).thenReturn("debit-card-event");
		when(objectMapper.readValue("debit-card-reply", DebitCardKafkaReply.class))
				.thenReturn(new DebitCardKafkaReply(
						DebitCardRegistrationResult.Status.REGISTERED, "Registrada"));
		RequestReplyFuture<Long, String, String> replyFuture = new RequestReplyFuture<>();
		replyFuture.complete(new ConsumerRecord<>("topic-response", 0, 1L, 10L, "debit-card-reply"));
		when(replyingTemplate.sendAndReceive(any(ProducerRecord.class), eq(Duration.ofSeconds(15))))
				.thenReturn(replyFuture);

		DebitCardRegistrationResult result = adapter.publish(debitCard).block();

		assertEquals(DebitCardRegistrationResult.Status.REGISTERED, result.status());
		ArgumentCaptor<ProducerRecord> requestCaptor = ArgumentCaptor.forClass(ProducerRecord.class);
		verify(replyingTemplate).sendAndReceive(requestCaptor.capture(), eq(Duration.ofSeconds(15)));
		assertEquals("topic-debit-card", requestCaptor.getValue().topic());
		assertEquals("debit-card-event", requestCaptor.getValue().value());
	}

	@SuppressWarnings("unchecked")
	private static ReplyingKafkaTemplate<Long, String, String> mockReplyingTemplate() {
		return mock(ReplyingKafkaTemplate.class);
	}
}

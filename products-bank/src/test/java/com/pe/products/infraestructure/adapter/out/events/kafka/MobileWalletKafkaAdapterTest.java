package com.pe.products.infraestructure.adapter.out.events.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import org.springframework.kafka.requestreply.KafkaReplyTimeoutException;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.requestreply.RequestReplyFuture;

import com.pe.products.application.exception.KafkaRequestReplyTimeoutException;
import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.model.MobileWalletRegistrationResult;
import com.pe.products.infraestructure.adapter.out.events.kafka.producer.MobileWalletKafkaAdapter;

import tools.jackson.databind.json.JsonMapper;

class MobileWalletKafkaAdapterTest {

	private static final Duration REPLY_TIMEOUT = Duration.ofSeconds(15);

	@Test
	void publishSendsRequestAndMapsSuccessfulReply() throws Exception {
		ReplyingKafkaTemplate<Long, String, String> replyingKafkaTemplate = mockReplyingTemplate();
		JsonMapper objectMapper = JsonMapper.builder().build();
		MobileWalletKafkaAdapter adapter = new MobileWalletKafkaAdapter(
				replyingKafkaTemplate, objectMapper, "topic-wallet", REPLY_TIMEOUT);
		MobileWallet mobileWallet = MobileWallet.builder()
				.documentType("DNI")
				.numberDocument("12345678")
				.cellular("999111222")
				.imei("imei")
				.email("user@example.com")
				.build();
		RequestReplyFuture<Long, String, String> replyFuture = new RequestReplyFuture<>();
		replyFuture.complete(new ConsumerRecord<>(
				"topic-wallet-response", 0, 1L, 10L,
				"{\"registered\":true,\"message\":\"La billetera se registró correctamente\"}"));
		when(replyingKafkaTemplate.sendAndReceive(any(ProducerRecord.class), eq(REPLY_TIMEOUT)))
				.thenReturn(replyFuture);

		MobileWalletRegistrationResult result = adapter.publish(mobileWallet).block();

		assertTrue(result.registered());
		assertEquals("La billetera se registró correctamente", result.message());
		ArgumentCaptor<ProducerRecord> requestCaptor = ArgumentCaptor.forClass(ProducerRecord.class);
		verify(replyingKafkaTemplate).sendAndReceive(requestCaptor.capture(), eq(REPLY_TIMEOUT));
		assertEquals("topic-wallet", requestCaptor.getValue().topic());
		assertTrue(requestCaptor.getValue().value().toString().contains("\"numberDocument\":\"12345678\""));
	}

	@Test
	void publishMapsReplyTimeoutToApplicationException() throws Exception {
		ReplyingKafkaTemplate<Long, String, String> replyingKafkaTemplate = mockReplyingTemplate();
		JsonMapper objectMapper = JsonMapper.builder().build();
		MobileWalletKafkaAdapter adapter = new MobileWalletKafkaAdapter(
				replyingKafkaTemplate, objectMapper, "topic-wallet", REPLY_TIMEOUT);
		MobileWallet mobileWallet = MobileWallet.builder().cellular("999111222").build();
		RequestReplyFuture<Long, String, String> replyFuture = new RequestReplyFuture<>();
		replyFuture.completeExceptionally(new KafkaReplyTimeoutException("Reply timeout"));
		when(replyingKafkaTemplate.sendAndReceive(any(ProducerRecord.class), eq(REPLY_TIMEOUT)))
				.thenReturn(replyFuture);

		KafkaRequestReplyTimeoutException exception = assertThrows(
				KafkaRequestReplyTimeoutException.class, () -> adapter.publish(mobileWallet).block());

		assertEquals(
				"No se recibió confirmación del registro de billetera dentro del tiempo esperado",
				exception.getMessage());
	}

	@SuppressWarnings("unchecked")
	private static ReplyingKafkaTemplate<Long, String, String> mockReplyingTemplate() {
		return mock(ReplyingKafkaTemplate.class);
	}
}

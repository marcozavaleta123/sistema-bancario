package com.pe.products.infraestructure.adapter.out.events.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Duration;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.requestreply.KafkaReplyTimeoutException;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.requestreply.RequestReplyFuture;

import com.pe.products.application.exception.WalletPaymentReplyTimeoutException;
import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.domain.model.WalletPaymentResult;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.WalletPaymentKafkaReply;
import com.pe.products.infraestructure.adapter.out.events.kafka.producer.WalletPaymentKafkaAdapter;

import tools.jackson.databind.ObjectMapper;

class WalletPaymentKafkaAdapterTest {

	private static final Duration REPLY_TIMEOUT = Duration.ofSeconds(15);

	@Test
	void publishSendsRequestAndMapsSuccessfulReply() throws Exception {
		ReplyingKafkaTemplate<Long, String, String> replyingKafkaTemplate = mockReplyingTemplate();
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		WalletPaymentKafkaAdapter adapter = new WalletPaymentKafkaAdapter(
				replyingKafkaTemplate, objectMapper, "topic-pay-wallet", REPLY_TIMEOUT);
		MobileWalletPayment payment = MobileWalletPayment.builder()
				.cellular1("999111222")
				.cellular2("888111222")
				.amount(new BigDecimal("25.50"))
				.description("transfer")
				.build();
		WalletPaymentKafkaReply kafkaReply = new WalletPaymentKafkaReply(
				WalletPaymentResult.Status.SAVED, "El pago se registró correctamente");
		when(objectMapper.writeValueAsString(payment)).thenReturn("payment-json");
		when(objectMapper.readValue("reply-json", WalletPaymentKafkaReply.class)).thenReturn(kafkaReply);
		RequestReplyFuture<Long, String, String> replyFuture = new RequestReplyFuture<>();
		replyFuture.complete(new ConsumerRecord<>("topic-wallet-response", 0, 1L, 10L, "reply-json"));
		when(replyingKafkaTemplate.sendAndReceive(any(ProducerRecord.class), eq(REPLY_TIMEOUT)))
				.thenReturn(replyFuture);

		WalletPaymentResult result = adapter.publish(payment).block();

		assertTrue(result.saved());
		assertEquals("El pago se registró correctamente", result.message());
		ArgumentCaptor<ProducerRecord> requestCaptor = ArgumentCaptor.forClass(ProducerRecord.class);
		verify(replyingKafkaTemplate).sendAndReceive(requestCaptor.capture(), eq(REPLY_TIMEOUT));
		assertEquals("topic-pay-wallet", requestCaptor.getValue().topic());
		assertEquals("payment-json", requestCaptor.getValue().value());
	}

	@Test
	void publishMapsReplyTimeoutToApplicationException() throws Exception {
		ReplyingKafkaTemplate<Long, String, String> replyingKafkaTemplate = mockReplyingTemplate();
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		WalletPaymentKafkaAdapter adapter = new WalletPaymentKafkaAdapter(
				replyingKafkaTemplate, objectMapper, "topic-pay-wallet", REPLY_TIMEOUT);
		MobileWalletPayment payment = MobileWalletPayment.builder()
				.cellular1("999111222")
				.cellular2("888111222")
				.build();
		when(objectMapper.writeValueAsString(payment)).thenReturn("payment-json");
		RequestReplyFuture<Long, String, String> replyFuture = new RequestReplyFuture<>();
		replyFuture.completeExceptionally(new KafkaReplyTimeoutException("Reply timeout"));
		when(replyingKafkaTemplate.sendAndReceive(any(ProducerRecord.class), eq(REPLY_TIMEOUT)))
				.thenReturn(replyFuture);

		WalletPaymentReplyTimeoutException exception = assertThrows(
				WalletPaymentReplyTimeoutException.class, () -> adapter.publish(payment).block());

		assertEquals("No se recibió confirmación del pago dentro del tiempo esperado", exception.getMessage());
	}

	@SuppressWarnings("unchecked")
	private static ReplyingKafkaTemplate<Long, String, String> mockReplyingTemplate() {
		return mock(ReplyingKafkaTemplate.class);
	}
}

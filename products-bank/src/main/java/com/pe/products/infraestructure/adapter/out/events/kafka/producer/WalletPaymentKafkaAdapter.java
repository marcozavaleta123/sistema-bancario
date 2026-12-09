package com.pe.products.infraestructure.adapter.out.events.kafka.producer;

import java.time.Duration;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.requestreply.KafkaReplyTimeoutException;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.stereotype.Component;

import com.pe.products.application.exception.WalletPaymentReplyTimeoutException;
import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.domain.model.WalletPaymentResult;
import com.pe.products.domain.port.out.WalletPaymentEventPublisherOutPort;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.WalletPaymentKafkaReply;

import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

@Component
public class WalletPaymentKafkaAdapter implements WalletPaymentEventPublisherOutPort {

	private final ReplyingKafkaTemplate<Long, String, String> replyingKafkaTemplate;
	private final ObjectMapper objectMapper;
	private final String requestTopic;
	private final Duration replyTimeout;

	public WalletPaymentKafkaAdapter(
			ReplyingKafkaTemplate<Long, String, String> replyingKafkaTemplate,
			ObjectMapper objectMapper,
			@Value("${app.kafka.topics.pay-wallet}") String requestTopic,
			@Value("${app.kafka.request-reply.timeout:15s}") Duration replyTimeout) {
		this.replyingKafkaTemplate = replyingKafkaTemplate;
		this.objectMapper = objectMapper;
		this.requestTopic = requestTopic;
		this.replyTimeout = replyTimeout;
	}

	@Override
	public Mono<WalletPaymentResult> publish(MobileWalletPayment walletPayment) {
		return Mono.fromCallable(() -> objectMapper.writeValueAsString(walletPayment))
				.flatMap(message -> {
					ProducerRecord<Long, String> request = new ProducerRecord<>(
							requestTopic, System.currentTimeMillis(), message);
					return Mono.fromFuture(replyingKafkaTemplate.sendAndReceive(request, replyTimeout));
				})
				.map(ConsumerRecord::value)
				.flatMap(reply -> Mono.fromCallable(
						() -> objectMapper.readValue(reply, WalletPaymentKafkaReply.class)))
				.map(reply -> new WalletPaymentResult(reply.getStatus(), reply.getMessage()))
				.onErrorMap(KafkaReplyTimeoutException.class,
						exception -> new WalletPaymentReplyTimeoutException(
								"No se recibió confirmación del pago dentro del tiempo esperado",
								exception));
	}
}

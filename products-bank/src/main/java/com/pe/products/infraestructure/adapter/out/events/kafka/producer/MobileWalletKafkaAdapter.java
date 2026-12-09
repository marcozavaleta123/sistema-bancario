package com.pe.products.infraestructure.adapter.out.events.kafka.producer;

import java.time.Duration;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.requestreply.KafkaReplyTimeoutException;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.stereotype.Component;

import com.pe.products.application.exception.KafkaRequestReplyTimeoutException;
import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.model.MobileWalletRegistrationResult;
import com.pe.products.domain.port.out.WalletEventPublisherOutPort;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MobileWalletKafkaReply;

import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

@Component
public class MobileWalletKafkaAdapter implements WalletEventPublisherOutPort {

	private final ReplyingKafkaTemplate<Long, String, String> replyingKafkaTemplate;
	private final ObjectMapper objectMapper;
	private final String requestTopic;
	private final Duration replyTimeout;

	public MobileWalletKafkaAdapter(
			ReplyingKafkaTemplate<Long, String, String> replyingKafkaTemplate,
			ObjectMapper objectMapper,
			@Value("${spring.kafka.template.default-topic}") String requestTopic,
			@Value("${app.kafka.request-reply.timeout:15s}") Duration replyTimeout) {
		this.replyingKafkaTemplate = replyingKafkaTemplate;
		this.objectMapper = objectMapper;
		this.requestTopic = requestTopic;
		this.replyTimeout = replyTimeout;
	}

	@Override
	public Mono<MobileWalletRegistrationResult> publish(MobileWallet mobileWallet) {
		return Mono.fromCallable(() -> objectMapper.writeValueAsString(mobileWallet))
				.flatMap(message -> {
					ProducerRecord<Long, String> request = new ProducerRecord<>(requestTopic, System.currentTimeMillis(), message);
					return Mono.fromFuture(replyingKafkaTemplate.sendAndReceive(request, replyTimeout));
				})
				.map(ConsumerRecord::value)
				.flatMap(reply -> Mono.fromCallable(() -> objectMapper.readValue(reply, MobileWalletKafkaReply.class)))
				.map(reply -> new MobileWalletRegistrationResult(reply.isRegistered(), reply.getMessage()))
				.onErrorMap(KafkaReplyTimeoutException.class, exception -> new KafkaRequestReplyTimeoutException("No se recibió confirmación del registro de billetera dentro del tiempo esperado", exception));
	}
}

package com.pe.products.infraestructure.adapter.out.events.kafka.producer;

import java.time.Duration;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.requestreply.KafkaReplyTimeoutException;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.stereotype.Component;

import com.pe.products.application.exception.KafkaRequestReplyTimeoutException;
import com.pe.products.domain.model.DebitCard;
import com.pe.products.domain.model.DebitCardRegistrationResult;
import com.pe.products.domain.port.out.DebitCardEventPublisherOutPort;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.DebitCardKafkaReply;
import com.pe.products.infraestructure.mapper.DebitCardMapper;

import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

@Component
public class DebitCardKafkaAdapter implements DebitCardEventPublisherOutPort {

	private final ReplyingKafkaTemplate<Long, String, String> replyingKafkaTemplate;
	private final ObjectMapper objectMapper;
	private final String requestTopic;
	private final Duration replyTimeout;

	public DebitCardKafkaAdapter(
			ReplyingKafkaTemplate<Long, String, String> replyingKafkaTemplate,
			ObjectMapper objectMapper,
			@Value("${app.kafka.topics.debit-card}") String requestTopic,
			@Value("${app.kafka.request-reply.timeout:15s}") Duration replyTimeout) {
		this.replyingKafkaTemplate = replyingKafkaTemplate;
		this.objectMapper = objectMapper;
		this.requestTopic = requestTopic;
		this.replyTimeout = replyTimeout;
	}

	@Override
	public Mono<DebitCardRegistrationResult> publish(DebitCard debitCard) {
		return Mono.fromCallable(() -> objectMapper.writeValueAsString(DebitCardMapper.debitCardToKafkaEvent(debitCard)))
				.flatMap(message -> {
					ProducerRecord<Long, String> request = new ProducerRecord<>(requestTopic, System.currentTimeMillis(), message);
					return Mono.fromFuture(replyingKafkaTemplate.sendAndReceive(request, replyTimeout));
				})
				.map(ConsumerRecord::value)
				.flatMap(reply -> Mono.fromCallable(() -> objectMapper.readValue(reply, DebitCardKafkaReply.class)))
				.map(reply -> new DebitCardRegistrationResult(reply.getStatus(), reply.getMessage()))
				.onErrorMap(KafkaReplyTimeoutException.class,
						exception -> new KafkaRequestReplyTimeoutException(
								"No se recibió confirmación para el registro de la tarjeta de débito",
								exception));
	}
}

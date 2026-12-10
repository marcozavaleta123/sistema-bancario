package com.pe.products.infraestructure.adapter.out.events.kafka.producer;

import java.time.Duration;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.requestreply.KafkaReplyTimeoutException;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.stereotype.Component;

import com.pe.products.application.exception.KafkaRequestReplyTimeoutException;
import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.domain.model.MovementDebitCardResult;
import com.pe.products.domain.port.out.MovementDebitCardPublisherOutPort;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MovementDebitCardKafkaReply;
import com.pe.products.infraestructure.mapper.MovementDebitCardMapper;

import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

@Component
public class MovementDebitCardKafkaAdapter implements MovementDebitCardPublisherOutPort {

	private final ReplyingKafkaTemplate<Long, String, String> replyingKafkaTemplate;
	private final ObjectMapper objectMapper;
	private final String requestTopic;
	private final Duration replyTimeout;

	public MovementDebitCardKafkaAdapter(
			ReplyingKafkaTemplate<Long, String, String> replyingKafkaTemplate,
			ObjectMapper objectMapper,
			@Value("${app.kafka.topics.movement-debit-card}") String requestTopic,
			@Value("${app.kafka.request-reply.timeout:15s}") Duration replyTimeout) {
		this.replyingKafkaTemplate = replyingKafkaTemplate;
		this.objectMapper = objectMapper;
		this.requestTopic = requestTopic;
		this.replyTimeout = replyTimeout;
	}

	@Override
	public Mono<MovementDebitCardResult> publish(MovementDebitCard movement) {
		return Mono.fromCallable(() -> objectMapper.writeValueAsString(
						MovementDebitCardMapper.movementToKafkaEvent(movement)))
				.flatMap(message -> Mono.fromFuture(
						replyingKafkaTemplate.sendAndReceive(
								new ProducerRecord<>(requestTopic, System.currentTimeMillis(), message),
								replyTimeout)))
				.map(ConsumerRecord::value)
				.flatMap(reply -> Mono.fromCallable(
						() -> objectMapper.readValue(reply, MovementDebitCardKafkaReply.class)))
				.map(reply -> new MovementDebitCardResult(reply.getStatus(), reply.getMessage()))
				.onErrorMap(KafkaReplyTimeoutException.class,
						exception -> new KafkaRequestReplyTimeoutException(
								"No se recibió confirmación del registro del movimiento de tarjeta de débito",
								exception));
	}
}

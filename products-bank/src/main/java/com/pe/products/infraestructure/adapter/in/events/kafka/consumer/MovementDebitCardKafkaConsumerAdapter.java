package com.pe.products.infraestructure.adapter.in.events.kafka.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Component;

import com.pe.products.domain.model.MovementDebitCardResult;
import com.pe.products.domain.port.in.ConsumeMovementDebitCardUseCase;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MovementDebitCardKafkaEvent;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MovementDebitCardKafkaReply;
import com.pe.products.infraestructure.mapper.MovementDebitCardMapper;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class MovementDebitCardKafkaConsumerAdapter {

	private static final Logger LOGGER = LoggerFactory.getLogger(MovementDebitCardKafkaConsumerAdapter.class);

	private final ObjectMapper objectMapper;
	private final ConsumeMovementDebitCardUseCase consumeMovementDebitCardUseCase;

	@KafkaListener(
			topics = "${app.kafka.topics.movement-debit-card}",
			groupId = "${app.kafka.consumer.movement-debit-card-group-id}",
			autoStartup = "${spring.kafka.listener.auto-startup:true}")
	@SendTo("${app.kafka.topics.response}")
	public String consume(ConsumerRecord<Long, String> record) throws Exception {
		MovementDebitCardKafkaReply reply;
		try {
			MovementDebitCardKafkaEvent event =
					objectMapper.readValue(record.value(), MovementDebitCardKafkaEvent.class);
			consumeMovementDebitCardUseCase
					.consume(MovementDebitCardMapper.kafkaEventToMovement(event))
					.block();
			reply = new MovementDebitCardKafkaReply(
					MovementDebitCardResult.Status.SAVED,
					"El movimiento de la tarjeta de débito se registró correctamente");
		} catch (Exception exception) {
			Throwable cause = reactor.core.Exceptions.unwrap(exception);
			LOGGER.error("Failed to persist debit card movement ({})", cause.getClass().getSimpleName());
			reply = new MovementDebitCardKafkaReply(
					MovementDebitCardResult.Status.PROCESSING_ERROR,
					"No se pudo registrar el movimiento de la tarjeta de débito");
		}
		return objectMapper.writeValueAsString(reply);
	}
}

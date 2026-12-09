package com.pe.products.infraestructure.adapter.in.events.kafka.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Component;

import com.pe.products.domain.model.DebitCard;
import com.pe.products.domain.model.DebitCardRegistrationResult;
import com.pe.products.domain.port.in.ConsumeDebitCardEventUseCase;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.DebitCardKafkaEvent;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.DebitCardKafkaReply;
import com.pe.products.infraestructure.mapper.DebitCardMapper;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class DebitCardKafkaConsumerAdapter {

	private static final Logger LOGGER = LoggerFactory.getLogger(DebitCardKafkaConsumerAdapter.class);

	private final ObjectMapper objectMapper;
	private final ConsumeDebitCardEventUseCase consumeDebitCardEventUseCase;

	@KafkaListener(
			topics = "${app.kafka.topics.debit-card}",
			groupId = "${app.kafka.consumer.debit-card-group-id}",
			autoStartup = "${spring.kafka.listener.auto-startup:true}")
	@SendTo("${app.kafka.topics.response}")
	public String consume(ConsumerRecord<Long, String> record) throws Exception {
		DebitCardKafkaReply reply;
		try {
			DebitCardKafkaEvent event = objectMapper.readValue(record.value(), DebitCardKafkaEvent.class);
			DebitCard debitCard = DebitCardMapper.kafkaEventToDebitCard(event);
			DebitCardRegistrationResult.Status status = consumeDebitCardEventUseCase.consume(debitCard).block();
			reply = switch (status) {
				case REGISTERED -> new DebitCardKafkaReply(status, "La tarjeta de débito se registró correctamente");
				case ALREADY_EXISTS -> new DebitCardKafkaReply(
						status, "La cuenta ya tiene una tarjeta de débito asociada");
				case ACCOUNT_NOT_FOUND -> new DebitCardKafkaReply(status, "No se encontró la cuenta indicada");
				case PROCESSING_ERROR -> new DebitCardKafkaReply(
						status, "No se pudo registrar la tarjeta de débito");
			};
		} catch (Exception exception) {
			Throwable cause = reactor.core.Exceptions.unwrap(exception);
			LOGGER.error("Failed to process debit card event", cause);
			reply = new DebitCardKafkaReply(
					DebitCardRegistrationResult.Status.PROCESSING_ERROR,
					"No se pudo registrar la tarjeta de débito");
		}
		return objectMapper.writeValueAsString(reply);
	}
}

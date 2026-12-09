package com.pe.products.infraestructure.adapter.in.events.kafka.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Component;

import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.port.in.ConsumeMobileWalletEventUseCase;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MobileWalletKafkaEvent;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MobileWalletKafkaReply;
import com.pe.products.infraestructure.mapper.MobileWalletMapper;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class MobileWalletKafkaConsumerAdapter {

	private static final Logger LOGGER = LoggerFactory.getLogger(MobileWalletKafkaConsumerAdapter.class);
	private final ObjectMapper objectMapper;
	private final ConsumeMobileWalletEventUseCase consumeMobileWalletEventUseCase;

	@KafkaListener(
			topics = "${spring.kafka.template.default-topic}",
			groupId = "${spring.kafka.consumer.group-id}",
			autoStartup = "${spring.kafka.listener.auto-startup:true}")
	@SendTo("${app.kafka.topics.wallet-response}")
	public String consume(ConsumerRecord<Long, String> record) throws Exception {
		MobileWalletKafkaReply reply;
		try {
			MobileWalletKafkaEvent event = objectMapper.readValue(record.value(), MobileWalletKafkaEvent.class);
			MobileWallet wallet = MobileWalletMapper.kafkaEventToMobileWallet(event);
			consumeMobileWalletEventUseCase.consume(wallet).block();
			reply = new MobileWalletKafkaReply(true, "La billetera se registró correctamente");
		} catch (Exception exception) {
			Throwable cause = reactor.core.Exceptions.unwrap(exception);
			LOGGER.error("Failed to process mobile wallet event", cause);
			reply = new MobileWalletKafkaReply(false, "No se pudo registrar la billetera en la base de datos");
		}
		return objectMapper.writeValueAsString(reply);
	}
}

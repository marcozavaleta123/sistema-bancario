package com.pe.products.infraestructure.adapter.in.events.kafka.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Component;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.domain.model.WalletPaymentResult;
import com.pe.products.domain.port.in.ConsumeWalletPaymentUseCase;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.WalletPaymentKafkaEvent;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.WalletPaymentKafkaReply;
import com.pe.products.infraestructure.mapper.WalletPaymentMapper;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class WalletPaymentKafkaConsumerAdapter {

	private static final Logger LOGGER = LoggerFactory.getLogger(WalletPaymentKafkaConsumerAdapter.class);
	private final ObjectMapper objectMapper;
	private final ConsumeWalletPaymentUseCase consumeWalletPaymentUseCase;

	@KafkaListener(
			topics = "${app.kafka.topics.pay-wallet}",
			groupId = "${app.kafka.consumer.pay-wallet-group-id}",
			autoStartup = "${spring.kafka.listener.auto-startup:true}")
	@SendTo("${app.kafka.topics.wallet-response}")
	public String consume(ConsumerRecord<Long, String> record) throws Exception {
		WalletPaymentKafkaReply reply;
		try {
			WalletPaymentKafkaEvent event = objectMapper.readValue(record.value(), WalletPaymentKafkaEvent.class);
			MobileWalletPayment mobileWalletPayment = WalletPaymentMapper.kafkaEventToWalletPayment(event);
			consumeWalletPaymentUseCase.consume(mobileWalletPayment).block();
			reply = new WalletPaymentKafkaReply(WalletPaymentResult.Status.SAVED, "La transferencia se realizó correctamente");
		} catch (Exception exception) {
			Throwable cause = reactor.core.Exceptions.unwrap(exception);
			LOGGER.error("Failed to process wallet payment event", cause);
			WalletPaymentResult.Status status = cause instanceof AppException
					? WalletPaymentResult.Status.VALIDATION_ERROR
					: WalletPaymentResult.Status.PROCESSING_ERROR;
			String message = status == WalletPaymentResult.Status.VALIDATION_ERROR
					? cause.getMessage()
					: "No se pudo registrar el pago en la base de datos";
			reply = new WalletPaymentKafkaReply(status, message);
		}
		return objectMapper.writeValueAsString(reply);
	}
}

package com.pe.products.infraestructure.mapper;

import com.pe.products.api.dto.DebitCardRequest;
import com.pe.products.domain.model.DebitCard;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.DebitCardKafkaEvent;
import com.pe.products.infraestructure.util.RandomUtil;

public class DebitCardMapper {

	public static DebitCard requestToDebitCard(DebitCardRequest request) {
		return DebitCard.builder()
				.numberDocumentClient(request.getNumberDocumentClient())
				.accountNumber(request.getAccountNumber())
				.numberDebitCard(RandomUtil.generateNumberCreditCard())
				.build();
	}

	public static DebitCardKafkaEvent debitCardToKafkaEvent(DebitCard debitCard) {
		DebitCardKafkaEvent event = new DebitCardKafkaEvent();
		event.setNumberDocumentClient(debitCard.getNumberDocumentClient());
		event.setAccountNumber(debitCard.getAccountNumber());
		event.setNumberDebitCard(debitCard.getNumberDebitCard());
		return event;
	}

	public static DebitCard kafkaEventToDebitCard(DebitCardKafkaEvent event) {
		return DebitCard.builder()
				.numberDocumentClient(event.getNumberDocumentClient())
				.accountNumber(event.getAccountNumber())
				.numberDebitCard(event.getNumberDebitCard())
				.build();
	}
}

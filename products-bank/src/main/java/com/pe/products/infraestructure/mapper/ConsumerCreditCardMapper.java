package com.pe.products.infraestructure.mapper;

import com.pe.products.api.dto.ConsumeCreditCardRequest;
import com.pe.products.api.dto.ConsumerCreditCardResponse;
import com.pe.products.domain.model.ConsumerCreditCard;
import com.pe.products.infraestructure.persistence.document.ConsumerCreditCardDocument;

public class ConsumerCreditCardMapper {
	
	public static ConsumerCreditCard documentToConsumer(ConsumerCreditCardDocument document) {
		return ConsumerCreditCard.builder()
				.numberCreditCard(document.getNumberCreditCard())
				.amount(document.getAmount())
				.description(document.getDescription())
				.consumerDate(document.getConsumerDate())
				.build();
    }
	
	public static ConsumerCreditCardDocument consumerToDocument(ConsumerCreditCard creditCard) {
		return ConsumerCreditCardDocument.builder()
				.numberCreditCard(creditCard.getNumberCreditCard())
				.amount(creditCard.getAmount())
				.description(creditCard.getDescription())
				.build();
    }
	
	public static ConsumerCreditCard requestToConsumer(ConsumeCreditCardRequest request) {
		return ConsumerCreditCard.builder()
				.numberCreditCard(request.getNumberCreditCard())
				.amount(request.getAmount())
				.description(request.getDescription())
				.build();
    }

	public static ConsumerCreditCardResponse consumerToResponse(ConsumerCreditCard consumer) {
		return new ConsumerCreditCardResponse()
				.numberCreditCard(consumer.getNumberCreditCard())
				.amount(consumer.getAmount())
				.description(consumer.getDescription())
				.consumerDate(consumer.getConsumerDate());
    }

}

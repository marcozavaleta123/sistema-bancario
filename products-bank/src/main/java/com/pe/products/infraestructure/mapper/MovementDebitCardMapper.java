package com.pe.products.infraestructure.mapper;

import com.pe.products.api.dto.MovementDebitCardResponse;
import com.pe.products.api.dto.MovementDebitCardRequest;
import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MovementDebitCardKafkaEvent;
import com.pe.products.infraestructure.persistence.document.MovementDebitCardDocument;

public class MovementDebitCardMapper {

	public static MovementDebitCard requestToMovement(MovementDebitCardRequest request) {
		return MovementDebitCard.builder()
				.numberDebitCard(request.getNumberDebitCard())
				.typeMovement("PAGO")
				.amount(request.getAmount())
				.description(request.getDescription())
				.build();
	}

	public static MovementDebitCardKafkaEvent movementToKafkaEvent(MovementDebitCard movement) {
		MovementDebitCardKafkaEvent event = new MovementDebitCardKafkaEvent();
		event.setNumberDebitCard(movement.getNumberDebitCard());
		event.setTypeMovement(movement.getTypeMovement());
		event.setAmount(movement.getAmount());
		event.setDescription(movement.getDescription());
		return event;
	}

	public static MovementDebitCard kafkaEventToMovement(MovementDebitCardKafkaEvent event) {
		return MovementDebitCard.builder()
				.numberDebitCard(event.getNumberDebitCard())
				.typeMovement(event.getTypeMovement())
				.amount(event.getAmount())
				.description(event.getDescription())
				.build();
	}

	public static MovementDebitCardDocument movementToDocument(MovementDebitCard movement) {
		return MovementDebitCardDocument.builder()
				.numberDebitCard(movement.getNumberDebitCard())
				.typeMovement(movement.getTypeMovement())
				.amount(movement.getAmount())
				.description(movement.getDescription())
				.build();
	}

	public static MovementDebitCard documentToMovement(MovementDebitCardDocument document) {
		return MovementDebitCard.builder()
				.numberDebitCard(document.getNumberDebitCard())
				.typeMovement(document.getTypeMovement())
				.amount(document.getAmount())
				.description(document.getDescription())
				.movementDate(document.getMovementDate())
				.build();
	}

	public static MovementDebitCardResponse movementToResponse(MovementDebitCard movement) {
		return new MovementDebitCardResponse()
				.numberDebitCard(movement.getNumberDebitCard())
				.typeMovement(movement.getTypeMovement())
				.amount(movement.getAmount())
				.description(movement.getDescription())
				.movementDate(movement.getMovementDate());
	}
}

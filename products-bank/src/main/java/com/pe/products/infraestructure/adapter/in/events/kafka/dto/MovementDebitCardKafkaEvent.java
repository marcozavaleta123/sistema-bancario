package com.pe.products.infraestructure.adapter.in.events.kafka.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MovementDebitCardKafkaEvent {

	private String numberDebitCard;
	private String typeMovement;
	private BigDecimal amount;
	private String description;
}

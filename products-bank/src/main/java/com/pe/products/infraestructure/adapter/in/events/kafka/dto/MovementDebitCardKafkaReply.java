package com.pe.products.infraestructure.adapter.in.events.kafka.dto;

import com.pe.products.domain.model.MovementDebitCardResult;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MovementDebitCardKafkaReply {

	private MovementDebitCardResult.Status status;
	private String message;
}

package com.pe.products.infraestructure.adapter.in.events.kafka.dto;

import com.pe.products.domain.model.DebitCardRegistrationResult;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DebitCardKafkaReply {

	private DebitCardRegistrationResult.Status status;
	private String message;
}

package com.pe.products.infraestructure.adapter.in.events.kafka.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DebitCardKafkaEvent {

	private String numberDocumentClient;
	private String accountNumber;
	private String numberDebitCard;
}

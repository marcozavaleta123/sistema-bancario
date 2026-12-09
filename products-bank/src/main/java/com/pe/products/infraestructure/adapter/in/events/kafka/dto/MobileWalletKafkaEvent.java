package com.pe.products.infraestructure.adapter.in.events.kafka.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MobileWalletKafkaEvent {

	private String documentType;
	private String numberDocument;
	private String firstName;
	private String lastName;
	private String cellular;
	private String imei;
	private String email;
}

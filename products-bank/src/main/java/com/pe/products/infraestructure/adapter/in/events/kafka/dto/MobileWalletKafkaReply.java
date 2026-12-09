package com.pe.products.infraestructure.adapter.in.events.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MobileWalletKafkaReply {

	private boolean registered;
	private String message;
}

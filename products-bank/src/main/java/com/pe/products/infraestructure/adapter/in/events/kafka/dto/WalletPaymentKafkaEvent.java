package com.pe.products.infraestructure.adapter.in.events.kafka.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class WalletPaymentKafkaEvent {

	private String cellular1;
	private String cellular2;
	private BigDecimal amount;
	private String description;
	private LocalDateTime dateRegister;
}

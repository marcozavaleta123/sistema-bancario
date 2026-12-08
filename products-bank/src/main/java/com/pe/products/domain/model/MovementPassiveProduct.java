package com.pe.products.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class MovementPassiveProduct {
	
	private String accountNumber;
	private String typeMovement;
	private BigDecimal amount;
	private BigDecimal previousBalance;
	private BigDecimal newBalance;
	private BigDecimal comissionTransactions;
	private LocalDateTime dateRegister;

}

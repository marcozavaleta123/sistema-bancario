package com.pe.products.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class TransferPassiveProduct {
	
	private String accountNumber1;
	private String accountNumber2;
	private String operation;
	private BigDecimal amount;
	private LocalDateTime dateRegister;

}

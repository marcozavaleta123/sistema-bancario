package com.pe.products.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class MobileWalletPayment {

	private String cellular1;
	private String cellular2;
	private String operation;
	private BigDecimal amount;
	private String description;
	private LocalDateTime dateRegister;
}

package com.pe.products.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PaymentActiveProduct {
	
	private String codeCredit;
	private BigDecimal amountPaid;
	private BigDecimal reamainingBalance;
    private LocalDateTime datePayment;

}

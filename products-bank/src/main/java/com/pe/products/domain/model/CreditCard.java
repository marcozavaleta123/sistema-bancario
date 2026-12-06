package com.pe.products.domain.model;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CreditCard {
	
	private String numberDocumentClient;
	private String creditType;
	private String numberCreditCard;
	private BigDecimal limitCreditCard;
	private BigDecimal consumerCurrent;

}

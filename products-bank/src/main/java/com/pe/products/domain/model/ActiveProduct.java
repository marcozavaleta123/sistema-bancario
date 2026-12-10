package com.pe.products.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ActiveProduct {
	
	private String numberDocumentClient;
	private String codeCredit;
	private String creditType;
	private BigDecimal amountCredits;
	private BigDecimal amountPaid;
	private LocalDate dateEnd;
	private LocalDateTime dateRegister;

}

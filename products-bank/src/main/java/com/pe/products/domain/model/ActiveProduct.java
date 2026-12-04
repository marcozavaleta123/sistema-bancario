package com.pe.products.domain.model;

import java.math.BigDecimal;

import com.pe.products.domain.enums.CreditTypeActiveProductEnum;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ActiveProduct {
	
	private String numberDocumentClient;
	private String creditType;
	private int numberCredits;
	private String creditCard;
	private String accountBankNumber;
	private BigDecimal creditCardLimit;
	
	public void applyBusinessRules() {
    	if(creditType.equals(CreditTypeActiveProductEnum.P.name())) {
    		numberCredits = 1;
        }
    }

}

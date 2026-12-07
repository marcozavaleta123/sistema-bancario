package com.pe.products.domain.model;

import java.math.BigDecimal;
import java.util.List;

import com.pe.products.domain.enums.TypePassiveProductEnum;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PassiveProduct {
	
	private String accountType;
    private String accountNumber;
    private String numberDocumentClient;
    private BigDecimal maintenanceFee;
    private Integer maximumMonthlyMovements;
    private BigDecimal minimumAmount;
    private List<Person> holders;
    private List<Person> signatories;
        
    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;
    
    public void applyBusinessRules() {
    	switch (TypePassiveProductEnum.fromCode(accountType)) {
	        case A -> maintenanceFee = BigDecimal.ZERO;
	
	        case C -> maximumMonthlyMovements = -1;
	        
	        case P -> {
	            maintenanceFee = BigDecimal.ZERO;
	            maximumMonthlyMovements = 1;
	        }
        }
    }

}

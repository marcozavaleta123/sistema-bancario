package com.pe.products.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.pe.products.domain.enums.TypeClientEnum;
import com.pe.products.domain.enums.TypePassiveProductEnum;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PassiveProduct {
	
	private String clientType;
	private String accountType;
    private String accountNumber;
    private String numberDocumentClient;
    private String numberDebitCard;
    private BigDecimal maintenanceFee;
    private Integer maximumMonthlyMovements;
    private BigDecimal minimumAmount;
    private int maxCommissionFreeTransactions;
    private BigDecimal comissionTransactions;
    private BigDecimal balance;
    private List<Person> holders;
    private List<Person> signatories;
    private LocalDateTime dateRegister;

    public void applyBusinessRules() {
		switch (TypeClientEnum.fromCode(clientType)) {
		    case V -> accountType = TypePassiveProductEnum.A.name();

		    case PY -> accountType = TypePassiveProductEnum.C.name();
		}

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

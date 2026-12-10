package com.pe.products.infraestructure.persistence.document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.pe.products.domain.enums.TypePassiveProductEnum;
import com.pe.products.domain.model.Person;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@Document(collection = "passiveProducts")
public class PassiveProductDocument {
	
	@Id
	private String id;
	
	private String clientType;
	private TypePassiveProductEnum accountType;
    private String accountNumber;
    private String numberDocumentClient;
    private String numberDebitCard;
    private BigDecimal maintenanceFee;
    private Integer maximumMonthlyMovements;
    private BigDecimal minimumAmount;
    private int maxCommissionFreeTransactions;
    private BigDecimal comissionTransactions;
    private List<Person> holders;
    private List<Person> signatories;
    
    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;
    
    @Builder.Default
    private LocalDateTime dateRegister = LocalDateTime.now();

}

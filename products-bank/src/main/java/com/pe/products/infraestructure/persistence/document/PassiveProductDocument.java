package com.pe.products.infraestructure.persistence.document;

import java.math.BigDecimal;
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
	
	private TypePassiveProductEnum accountType;
    private String accountNumber;
    private String numberDocumentClient;
    private BigDecimal maintenanceFee;
    private Integer maximumMonthlyMovements;
    private BigDecimal balance;
    private BigDecimal minimumAmount;
    private List<Person> holders;
    private List<Person> signatories;

}

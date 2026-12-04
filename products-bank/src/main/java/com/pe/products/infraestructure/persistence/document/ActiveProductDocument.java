package com.pe.products.infraestructure.persistence.document;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.pe.products.domain.enums.CreditTypeActiveProductEnum;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@Document(collection = "activeProducts")
public class ActiveProductDocument {
	
	@Id
	private String id;
	
	private String numberDocumentClient;
	private CreditTypeActiveProductEnum creditType;
	private int numberCredits;
	private String creditCard;
	private String accountBankNumber;
	private BigDecimal creditCardLimit;

}

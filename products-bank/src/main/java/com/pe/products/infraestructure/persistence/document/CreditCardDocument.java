package com.pe.products.infraestructure.persistence.document;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@Document(collection = "creditCards")
public class CreditCardDocument {
	
	@Id
	private String id;
	
	private String numberDocumentClient;
	private String creditType;
	private String numberCreditCard;
	private BigDecimal limitCreditCard;
	
	@Builder.Default
	private BigDecimal consumerCurrent = BigDecimal.ZERO;

}

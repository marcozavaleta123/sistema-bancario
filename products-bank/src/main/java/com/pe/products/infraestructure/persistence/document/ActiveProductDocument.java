package com.pe.products.infraestructure.persistence.document;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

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
	private String codeCredit;
	private String creditType;
	private BigDecimal amountCredits;
	private LocalDate dateEnd;
	
	@Builder.Default
	private BigDecimal amountPaid = BigDecimal.ZERO;
	
	@Builder.Default
	private LocalDateTime dateRegister = LocalDateTime.now();

}

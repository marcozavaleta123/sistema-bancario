package com.pe.products.infraestructure.persistence.document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@Document(collection = "paymentActiveProducts")
public class PaymentActiveProductDocument {
	
	@Id
	private String id;
	
	private String numberDocumentClient;
	private String codeCredit;
	private BigDecimal amountPaid;
	private BigDecimal reamainingBalance;
	
	@Builder.Default
	private LocalDateTime datePayment = LocalDateTime.now();

}

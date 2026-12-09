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
@Document(collection = "transferPassiveProducts")
public class TransferPassiveProductDocument {

	@Id
	private String id;
	private String accountNumber1;
	private String accountNumber2;
	private String operation;
	private BigDecimal amount;
	
	@Builder.Default
	private LocalDateTime dateRegister = LocalDateTime.now();
}

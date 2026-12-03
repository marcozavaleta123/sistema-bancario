package com.pe.products.infraestructure.persistence.document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.mongodb.core.mapping.Document;

import com.pe.products.domain.enums.TypeMoventPassiveProductEnum;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@Document(collection = "movementPassiveProducts")
public class MovementPassiveProductDocument {
	
	private String accountNumber;
	private TypeMoventPassiveProductEnum typeMovement;
	private BigDecimal amount;
	private BigDecimal previousBalance;
	private BigDecimal newBalance;
	@Builder.Default
	private LocalDateTime dateRegister = LocalDateTime.now();

}

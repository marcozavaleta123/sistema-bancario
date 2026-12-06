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
@Document(collection = "consumerCreditCards")
public class ConsumerCreditCardDocument {
	
	@Id
	private String id;
	
	private String numberCreditCard;
    private BigDecimal amount;
    private String description;
    
    @Builder.Default
    private LocalDateTime consumerDate = LocalDateTime.now();
}

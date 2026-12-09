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
@Document(collection = "mobileWallets")
public class MobileWalletDocument {

	@Id
	private String id;

	private String documentType;
	private String numberDocument;
	private String firstName;
	private String lastName;
	private String cellular;
	private String imei;
	private String email;
	
	@Builder.Default
	private BigDecimal balance = BigDecimal.ZERO;

}

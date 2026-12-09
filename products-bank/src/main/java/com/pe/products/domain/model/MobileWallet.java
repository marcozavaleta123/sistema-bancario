package com.pe.products.domain.model;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@ToString
public class MobileWallet {

	private String documentType;
	private String numberDocument;
	private String firstName;
	private String lastName;
	private String cellular;
	private String imei;
	private String email;
	private BigDecimal balance;
}

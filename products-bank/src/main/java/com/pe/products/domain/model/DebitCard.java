package com.pe.products.domain.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class DebitCard {

	private String numberDocumentClient;
	private String accountNumber;
	private String numberDebitCard;
}

package com.pe.products.infraestructure.mapper;

import com.pe.products.api.dto.CreditCardRequest;
import com.pe.products.domain.model.CreditCard;
import com.pe.products.infraestructure.persistence.document.CreditCardDocument;
import com.pe.products.infraestructure.util.RandomUtil;

public class CreditCardMapper {
	
	public static CreditCard documentToCreditCard(CreditCardDocument document) {
		return CreditCard.builder()
				.numberDocumentClient(document.getNumberDocumentClient())
				.creditType(document.getCreditType())
				.numberCreditCard(document.getNumberCreditCard())
				.limitCreditCard(document.getLimitCreditCard())
				.consumerCurrent(document.getConsumerCurrent())
				.build();
    }
	
	public static CreditCardDocument creditCardToDocument(CreditCard creditCard) {
		return CreditCardDocument.builder()
				.numberDocumentClient(creditCard.getNumberDocumentClient())
				.creditType(creditCard.getCreditType())
				.numberCreditCard(RandomUtil.generateNumberCreditCard())
				.limitCreditCard(creditCard.getLimitCreditCard())
				.build();
    }
	
	public static CreditCard requestToCreditCard(CreditCardRequest request) {
		return CreditCard.builder()
				.numberDocumentClient(request.getNumberDocumentClient())
				.limitCreditCard(request.getLimitCreditCard())
				.build();
    }

}

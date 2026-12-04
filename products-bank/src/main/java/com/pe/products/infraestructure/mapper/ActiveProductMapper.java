package com.pe.products.infraestructure.mapper;

import com.pe.products.api.dto.ActiveProductRequest;
import com.pe.products.domain.enums.CreditTypeActiveProductEnum;
import com.pe.products.domain.model.ActiveProduct;
import com.pe.products.infraestructure.persistence.document.ActiveProductDocument;

public class ActiveProductMapper {
	
	public static ActiveProduct documentToPassive(ActiveProductDocument document) {
		return ActiveProduct.builder()
				.numberDocumentClient(document.getNumberDocumentClient())
				.creditType(document.getCreditType().getValue())
				.numberCredits(document.getNumberCredits())
				.creditCard(document.getCreditCard())
				.accountBankNumber(document.getAccountBankNumber())
				.creditCardLimit(document.getCreditCardLimit())
				.build();
    }
	
	public static ActiveProductDocument activeToDocument(ActiveProduct activeProduct) {
		activeProduct.applyBusinessRules();
		return ActiveProductDocument.builder()
				.numberDocumentClient(activeProduct.getNumberDocumentClient())
				.creditType(CreditTypeActiveProductEnum.fromCode(activeProduct.getCreditType()))
				.numberCredits(activeProduct.getNumberCredits())
				.creditCard(activeProduct.getCreditCard())
				.accountBankNumber(activeProduct.getAccountBankNumber())
				.creditCardLimit(activeProduct.getCreditCardLimit())
				.build();
    }
	
	public static ActiveProduct requestToActiveProduct(ActiveProductRequest request) {
		return ActiveProduct.builder()
				.numberDocumentClient(request.getNumberDocumentClient())
				.creditType(request.getCreditType())
				.numberCredits(request.getNumberCredits())
				.creditCard(request.getCreditCard())
				.accountBankNumber(request.getAccountBankNumber())
				.creditCardLimit(request.getCreditCardLimit())
				.build();
    }

}

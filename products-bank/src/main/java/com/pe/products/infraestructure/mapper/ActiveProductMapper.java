package com.pe.products.infraestructure.mapper;

import com.pe.products.api.dto.ActiveProductRequest;
import com.pe.products.api.dto.ActiveProductResponse;
import com.pe.products.domain.enums.TypeClientEnum;
import com.pe.products.domain.model.ActiveProduct;
import com.pe.products.infraestructure.persistence.document.ActiveProductDocument;
import com.pe.products.infraestructure.util.RandomUtil;

public class ActiveProductMapper {
	
	public static ActiveProduct documentToActive(ActiveProductDocument document) {
		return ActiveProduct.builder()
				.numberDocumentClient(document.getNumberDocumentClient())
				.codeCredit(document.getCodeCredit())
				.creditType(document.getCreditType())
				.amountCredits(document.getAmountCredits())
				.amountPaid(document.getAmountPaid())
				.dateEnd(document.getDateEnd())
				.build();
    }
	
	public static ActiveProductDocument activeToDocument(ActiveProduct activeProduct) {
		return ActiveProductDocument.builder()
				.numberDocumentClient(activeProduct.getNumberDocumentClient())
				.codeCredit(RandomUtil.generateCode())
				.creditType(activeProduct.getCreditType())
				.amountCredits(activeProduct.getAmountCredits())
				.dateEnd(activeProduct.getDateEnd())
				.build();
    }
	
	public static ActiveProduct requestToActiveProduct(ActiveProductRequest request) {
		return ActiveProduct.builder()
				.numberDocumentClient(request.getNumberDocumentClient())
				.amountCredits(request.getAmountCredits())
				.dateEnd(request.getDateEnd())
				.build();
    }

	public static ActiveProductResponse activeToResponse(ActiveProduct activeProduct) {
		return new ActiveProductResponse()
				.numberDocumentClient(activeProduct.getNumberDocumentClient())
				.codeCredit(activeProduct.getCodeCredit())
				.creditType(TypeClientEnum.fromCode(activeProduct.getCreditType()).getValue())
				.amountCredits(activeProduct.getAmountCredits())
				.amountPaid(activeProduct.getAmountPaid())
				.dateEnd(activeProduct.getDateEnd());
	}

}

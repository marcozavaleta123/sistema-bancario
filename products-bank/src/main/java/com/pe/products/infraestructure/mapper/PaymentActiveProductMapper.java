package com.pe.products.infraestructure.mapper;

import com.pe.products.api.dto.PaymentActiveProductRequest;
import com.pe.products.api.dto.PaymentActiveProductResponse;
import com.pe.products.domain.model.PaymentActiveProduct;
import com.pe.products.infraestructure.persistence.document.PaymentActiveProductDocument;

public class PaymentActiveProductMapper {
	
	public static PaymentActiveProduct documentToPayment(PaymentActiveProductDocument document) {
		return PaymentActiveProduct.builder()
				.codeCredit(document.getCodeCredit())
				.amountPaid(document.getAmountPaid())
				.reamainingBalance(document.getReamainingBalance())
				.datePayment(document.getDatePayment())
				.build();
    }
	
	public static PaymentActiveProductDocument paymentToDocument(PaymentActiveProduct payment) {
		return PaymentActiveProductDocument.builder()
				.codeCredit(payment.getCodeCredit())
				.amountPaid(payment.getAmountPaid())
				.reamainingBalance(payment.getReamainingBalance())
				.build();
    }

	public static PaymentActiveProduct requestToPayment(PaymentActiveProductRequest request) {
		return PaymentActiveProduct.builder()
				.codeCredit(request.getCodeCredit())
				.amountPaid(request.getAmountPaid())
				.build();
    }

	public static PaymentActiveProductResponse paymentToResponse(PaymentActiveProduct payment) {
		return new PaymentActiveProductResponse()
				.codeCredit(payment.getCodeCredit())
				.amountPaid(payment.getAmountPaid())
				.remainingBalance(payment.getReamainingBalance())
				.datePayment(payment.getDatePayment());
	}
	
}

package com.pe.products.infraestructure.mapper;

import com.pe.products.api.dto.TransferPassiveProductRequest;
import com.pe.products.domain.model.TransferPassiveProduct;
import com.pe.products.infraestructure.persistence.document.TransferPassiveProductDocument;

public class TransferPassiveProductMapper {

	public static TransferPassiveProduct requestToTransfer(TransferPassiveProductRequest request) {
		return TransferPassiveProduct.builder()
				.accountNumber1(request.getAccountNumber1())
				.accountNumber2(request.getAccountNumber2())
				.amount(request.getAmount())
				.build();
	}

	public static TransferPassiveProductDocument transferToDocument(TransferPassiveProduct transfer) {
		return TransferPassiveProductDocument.builder()
				.accountNumber1(transfer.getAccountNumber1())
				.accountNumber2(transfer.getAccountNumber2())
				.operation(transfer.getOperation())
				.amount(transfer.getAmount())
				.dateRegister(transfer.getDateRegister())
				.build();
	}

	public static TransferPassiveProduct documentToTransfer(TransferPassiveProductDocument document) {
		return TransferPassiveProduct.builder()
				.accountNumber1(document.getAccountNumber1())
				.accountNumber2(document.getAccountNumber2())
				.operation(document.getOperation())
				.amount(document.getAmount())
				.dateRegister(document.getDateRegister())
				.build();
	}
}

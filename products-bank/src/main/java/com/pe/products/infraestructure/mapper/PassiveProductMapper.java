package com.pe.products.infraestructure.mapper;

import com.pe.products.api.dto.PassiveProductRequest;
import com.pe.products.domain.enums.TypePassiveProductEnum;
import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.infraestructure.persistence.document.PassiveProductDocument;

public class PassiveProductMapper {
	
	public static PassiveProduct documentToPassive(PassiveProductDocument document) {
		return PassiveProduct.builder()
				.accountType(document.getAccountType().getValue())
				.accountNumber(document.getAccountNumber())
				.numberDocumentClient(document.getNumberDocumentClient())
				.maintenanceFee(document.getMaintenanceFee())
				.maximumMonthlyMovements(document.getMaximumMonthlyMovements())
				.balance(document.getBalance())
				.build();
    }
	
	public static PassiveProductDocument passiveToDocument(PassiveProduct passiveProduct) {
		passiveProduct.applyBusinessRules();
		return PassiveProductDocument.builder()
				.accountType(TypePassiveProductEnum.fromCode(passiveProduct.getAccountType()))
				.accountNumber(passiveProduct.getAccountNumber())
				.numberDocumentClient(passiveProduct.getNumberDocumentClient())
				.maintenanceFee(passiveProduct.getMaintenanceFee())
				.maximumMonthlyMovements(passiveProduct.getMaximumMonthlyMovements())
				.balance(passiveProduct.getBalance())
				.build();
    }
	
	public static PassiveProduct requestToPassiveProduct(PassiveProductRequest request) {
		return PassiveProduct.builder()
				.accountType(request.getAccountType())
				.accountNumber(request.getAccountNumber())
				.numberDocumentClient(request.getNumberDocumentClient())
				.maintenanceFee(request.getMaintenanceFee())
				.maximumMonthlyMovements(request.getMaximumMonthlyMovements())
				.build();
    }

}

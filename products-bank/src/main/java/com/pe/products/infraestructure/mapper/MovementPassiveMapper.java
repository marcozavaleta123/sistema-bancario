package com.pe.products.infraestructure.mapper;

import com.pe.products.api.dto.MovementPassiveProductRequest;
import com.pe.products.api.dto.MovementPassiveProductResponseListInner;
import com.pe.products.domain.enums.TypeMoventPassiveProductEnum;
import com.pe.products.domain.model.MovementPassiveProduct;
import com.pe.products.infraestructure.persistence.document.MovementPassiveProductDocument;

public class MovementPassiveMapper {
	
	public static MovementPassiveProduct documentToMovement(MovementPassiveProductDocument document) {
		return MovementPassiveProduct.builder()
				.accountNumber(document.getAccountNumber())
				.typeMovement(document.getTypeMovement().getValue())
				.amount(document.getAmount())
				.previousBalance(document.getPreviousBalance())
				.newBalance(document.getNewBalance())
				.dateRegister(document.getDateRegister())
				.build();
    }
	
	public static MovementPassiveProductDocument movementToDocument(MovementPassiveProduct movement) {
		return MovementPassiveProductDocument.builder()
				.typeMovement(TypeMoventPassiveProductEnum.fromCode(movement.getTypeMovement()))
				.accountNumber(movement.getAccountNumber())
				.amount(movement.getAmount())
				.previousBalance(movement.getPreviousBalance())
				.newBalance(movement.getNewBalance())
				.build();
    }
	
	public static MovementPassiveProduct requestToPassiveMovement(MovementPassiveProductRequest request) {
		return MovementPassiveProduct.builder()
				.accountNumber(request.getAccountNumber())
                .typeMovement(request.getTypeMovement())
                .amount(request.getAmount())
				.build();
    }

	public static MovementPassiveProductResponseListInner movementToResponse(MovementPassiveProduct movement) {
		return new MovementPassiveProductResponseListInner()
				.accountNumber(movement.getAccountNumber())
				.typeMovement(movement.getTypeMovement())
				.amount(movement.getAmount())
				.previousBalance(movement.getPreviousBalance())
				.newBalance(movement.getNewBalance())
				.dateRegister(movement.getDateRegister());
	}

}

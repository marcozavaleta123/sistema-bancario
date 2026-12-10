package com.pe.products.domain.model;

public record MovementDebitCardResult(Status status, String message) {

	public enum Status {
		SAVED,
		PROCESSING_ERROR
	}
}

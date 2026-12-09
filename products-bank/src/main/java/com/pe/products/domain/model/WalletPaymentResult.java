package com.pe.products.domain.model;

public record WalletPaymentResult(Status status, String message) {

	public boolean saved() {
		return status == Status.SAVED;
	}

	public enum Status {
		SAVED,
		VALIDATION_ERROR,
		PROCESSING_ERROR
	}
}

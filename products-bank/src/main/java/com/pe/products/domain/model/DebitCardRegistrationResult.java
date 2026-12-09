package com.pe.products.domain.model;

public record DebitCardRegistrationResult(Status status, String message) {

	public enum Status {
		REGISTERED,
		ALREADY_EXISTS,
		ACCOUNT_NOT_FOUND,
		PROCESSING_ERROR
	}
}

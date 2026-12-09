package com.pe.products.application.exception;

public class WalletPaymentReplyTimeoutException extends KafkaRequestReplyTimeoutException {

	public WalletPaymentReplyTimeoutException(String message, Throwable cause) {
		super(message, cause);
	}
}

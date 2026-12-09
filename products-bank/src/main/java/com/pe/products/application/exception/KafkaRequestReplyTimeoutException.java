package com.pe.products.application.exception;

public class KafkaRequestReplyTimeoutException extends RuntimeException {

	public KafkaRequestReplyTimeoutException(String message, Throwable cause) {
		super(message, cause);
	}
}

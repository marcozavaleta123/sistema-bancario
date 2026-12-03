package com.pe.products.application.exception;

import lombok.Getter;

@Getter
public class AppException extends RuntimeException {

	public AppException(String message) {
        super(message);
    }

}

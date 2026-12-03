package com.pe.products.domain.enums;

import com.pe.products.domain.exception.ModelException;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum TypeMoventPassiveProductEnum {
	
	D("DEPÓSITO"),
	
	R("RETIRO");

	private final String value;

	public String getValue() {
		return value;
	}

	public static TypeMoventPassiveProductEnum fromCode(String code) {
		try {
			return TypeMoventPassiveProductEnum.valueOf(code);
		} catch (IllegalArgumentException | NullPointerException ex) {
			throw new ModelException("Tipo de movimiento de cuenta bancaria no permitido: " + code);
		}
	}
}

package com.pe.products.domain.enums;

import com.pe.products.domain.exception.ModelException;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum CreditTypeActiveProductEnum {
	
	P("PERSONAL"), E("EMPRESARIAL");

	private final String value;

	public String getValue() {
		return value;
	}

	public static CreditTypeActiveProductEnum fromCode(String code) {
		try {
			return CreditTypeActiveProductEnum.valueOf(code);
		} catch (IllegalArgumentException | NullPointerException ex) {
			throw new ModelException("Tipo de producto activo no permitido : " + code);
		}
	}

}

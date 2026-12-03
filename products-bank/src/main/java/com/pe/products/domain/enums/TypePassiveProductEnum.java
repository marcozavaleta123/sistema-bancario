package com.pe.products.domain.enums;

import com.pe.products.domain.exception.ModelException;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum TypePassiveProductEnum {

	A("AHORRO"), C("CUENTA CORRIENTE"), P("PLAZO FIJO");

	private final String value;

	public String getValue() {
		return value;
	}

	public static TypePassiveProductEnum fromCode(String code) {
		try {
			return TypePassiveProductEnum.valueOf(code);
		} catch (IllegalArgumentException | NullPointerException ex) {
			throw new ModelException("Tipo de producto pasivo no permitido: " + code);
		}
	}

}

package com.pe.products.domain.enums;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum TypeClientEnum {
	
	P("PERSONAL"),
    E("EMPRESARIAL");
	
	private final String value;
	
    public String getValue() {
		return value;
	}

}

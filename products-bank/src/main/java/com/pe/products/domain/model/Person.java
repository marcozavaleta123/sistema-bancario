package com.pe.products.domain.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class Person {
	
	private String numberDocument;
	private String name;

}

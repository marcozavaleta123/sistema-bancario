package com.pe.products.domain.port.in;

import com.pe.products.domain.model.ActiveProduct;

import reactor.core.publisher.Mono;

public interface ActiveProductUseCase {
	
	Mono<String> create(ActiveProduct activeProduct);

}

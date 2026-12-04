package com.pe.products.domain.port.out;

import com.pe.products.domain.model.ActiveProduct;

import reactor.core.publisher.Mono;

public interface ActiveProductRepositoryOutPort {
	
	Mono<ActiveProduct> save(ActiveProduct activeProduct);

}

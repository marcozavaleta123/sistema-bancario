package com.pe.products.domain.port.in;

import com.pe.products.domain.model.TransferPassiveProduct;

import reactor.core.publisher.Mono;

public interface TransferPassiveProductUseCase {
	
	Mono<String> transfer(TransferPassiveProduct transfer);

}

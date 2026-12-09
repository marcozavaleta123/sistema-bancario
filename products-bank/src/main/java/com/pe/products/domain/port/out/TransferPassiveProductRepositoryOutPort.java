package com.pe.products.domain.port.out;

import com.pe.products.domain.model.TransferPassiveProduct;

import reactor.core.publisher.Mono;

public interface TransferPassiveProductRepositoryOutPort {

	Mono<TransferPassiveProduct> save(TransferPassiveProduct transferPassiveProduct);
}

package com.pe.products.domain.port.out;

import com.pe.products.domain.model.PaymentActiveProduct;

import reactor.core.publisher.Mono;

public interface PaymentActiveProductRepositoryOutPort {
	
	Mono<PaymentActiveProduct> processPayment(PaymentActiveProduct request);

}

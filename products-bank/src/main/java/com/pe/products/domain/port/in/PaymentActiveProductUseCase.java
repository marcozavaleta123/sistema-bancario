package com.pe.products.domain.port.in;

import com.pe.products.domain.model.PaymentActiveProduct;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PaymentActiveProductUseCase {
	
	Mono<String> processPayment(PaymentActiveProduct paymentActiveProduct);

	Flux<PaymentActiveProduct> findByCodeCredit(String codeCredit);

}

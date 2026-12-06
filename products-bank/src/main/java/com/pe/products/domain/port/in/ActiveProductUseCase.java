package com.pe.products.domain.port.in;

import java.math.BigDecimal;

import com.pe.products.domain.model.ActiveProduct;

import reactor.core.publisher.Mono;

public interface ActiveProductUseCase {
	
	Mono<ActiveProduct> findByCodeCredit(String codeCredit);
	
	Mono<String> create(ActiveProduct activeProduct);
	
	Mono<Long> updateAmountPaidByCodeCredit(String codeCredit, BigDecimal amountPaid);
	
}

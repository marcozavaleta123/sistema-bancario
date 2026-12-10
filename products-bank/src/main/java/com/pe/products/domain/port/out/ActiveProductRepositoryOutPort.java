package com.pe.products.domain.port.out;

import java.math.BigDecimal;

import com.pe.products.domain.model.ActiveProduct;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ActiveProductRepositoryOutPort {
	
	Mono<ActiveProduct> save(ActiveProduct activeProduct);
	
	Mono<ActiveProduct> findByCodeCredit(String codeCredit);

	Flux<ActiveProduct> findByNumberDocumentClient(String numberDocumentClient);
	
	Flux<ActiveProduct> findByNumberDocumentClientAndCreditType(String numberDocumentClient, String creditType);
	
	Mono<Long> updateAmountPaidByCodeCredit(String codeCredit, BigDecimal amountPaid);
	
}

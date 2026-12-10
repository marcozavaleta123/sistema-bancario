package com.pe.products.infraestructure.persistence.repository;

import java.math.BigDecimal;

import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.mongodb.repository.Update;

import com.pe.products.infraestructure.persistence.document.ActiveProductDocument;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ActiveProductRepository extends ReactiveMongoRepository<ActiveProductDocument, String> {
	
	Mono<ActiveProductDocument> findByCodeCredit(String codeCredit);
	
	Flux<ActiveProductDocument> findByNumberDocumentClient(String numberDocumentClient);

	Flux<ActiveProductDocument> findByNumberDocumentClientAndCreditType(String numberDocumentClient, String creditType);
	
	@Query("{ 'codeCredit': ?0 }")
	@Update("{ '$set': { 'amountPaid': ?1 } }")
	Mono<Long> updateAmountPaidByCodeCredit(String codeCredit, BigDecimal amountPaid);

}

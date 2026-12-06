package com.pe.products.infraestructure.persistence.repository;

import java.math.BigDecimal;

import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.mongodb.repository.Update;

import com.pe.products.infraestructure.persistence.document.CreditCardDocument;

import reactor.core.publisher.Mono;

public interface CreditCardRepository extends ReactiveMongoRepository<CreditCardDocument, String> {
	
	Mono<CreditCardDocument> findByNumberDocumentClient(String numberDocumentClient);
	
	Mono<CreditCardDocument> findByNumberCreditCard(String numberCreditCard);
	
	@Query("{ 'numberCreditCard': ?0 }")
	@Update("{ '$set': { 'consumerCurrent': ?1 } }")
	Mono<Long> updateConsumerCreditCard(String numberCreditCard, BigDecimal consumerCurrent);

}

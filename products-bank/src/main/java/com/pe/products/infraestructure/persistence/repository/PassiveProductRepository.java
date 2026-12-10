package com.pe.products.infraestructure.persistence.repository;

import java.math.BigDecimal;

import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.mongodb.repository.Update;

import com.pe.products.infraestructure.persistence.document.PassiveProductDocument;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PassiveProductRepository extends ReactiveMongoRepository<PassiveProductDocument, String> {
	
	Mono<PassiveProductDocument> findByAccountNumber(String accountNumber);

	Flux<PassiveProductDocument> findByNumberDocumentClient(String numberDocumentClient);

	Mono<PassiveProductDocument> findByAccountNumberAndNumberDocumentClient(String accountNumber, String numberDocumentClient);
	
	Mono<Long> countByNumberDocumentClientAndAccountType(String numberDocumentClient, String accountType);
	
	Mono<PassiveProductDocument> findByNumberDebitCard(String numberDebitCard);

	@Query("{ 'accountNumber': ?0 }")
	@Update("{ '$set': { 'balance': ?1 } }")
	Mono<Long> updateBalanceByAccountNumber(String accountNumber, BigDecimal balance);

	@Query("{ 'accountNumber': ?0, 'numberDocumentClient': ?1, 'numberDebitCard': null }")
	@Update("{ '$set': { 'numberDebitCard': ?2 } }")
	Mono<Long> assignDebitCardNumberIfUnassigned(String accountNumber, String numberDocumentClient, String numberDebitCard);

}

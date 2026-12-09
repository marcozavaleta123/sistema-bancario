package com.pe.products.infraestructure.persistence.repository;

import java.math.BigDecimal;

import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.mongodb.repository.Update;

import com.pe.products.infraestructure.persistence.document.MobileWalletDocument;

import reactor.core.publisher.Mono;

public interface MobileWalletRepository extends ReactiveMongoRepository<MobileWalletDocument, String> {

	Mono<MobileWalletDocument> findByCellular(String cellular);
	
	Mono<MobileWalletDocument> findByNumberDocument(String numberDocument);
	
	@Query("{ 'cellular': ?0 }")
	@Update("{ '$set': { 'balance': ?1 } }")
	Mono<Long> updateBalance(String cellular, BigDecimal balance);
}

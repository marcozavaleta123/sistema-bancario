package com.pe.products.infraestructure.persistence.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.pe.products.infraestructure.persistence.document.MovementDebitCardDocument;

import reactor.core.publisher.Flux;

public interface MovementDebitCardRepository
		extends ReactiveMongoRepository<MovementDebitCardDocument, String> {

	Flux<MovementDebitCardDocument> findTop10ByNumberDebitCardOrderByMovementDateDesc(String numberDebitCard);
}

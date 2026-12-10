package com.pe.products.infraestructure.persistence.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.pe.products.infraestructure.persistence.document.ConsumerCreditCardDocument;

import reactor.core.publisher.Flux;

public interface ConsumerCreditCardRepository extends ReactiveMongoRepository<ConsumerCreditCardDocument, String> {
	
	Flux<ConsumerCreditCardDocument> findTop10ByNumberCreditCardOrderByConsumerDateDesc(String numberCreditCard);

}

package com.pe.products.infraestructure.persistence.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.pe.products.infraestructure.persistence.document.PaymentActiveProductDocument;

import reactor.core.publisher.Flux;

public interface PaymentActiveProductRepository extends ReactiveMongoRepository<PaymentActiveProductDocument, String> {

	Flux<PaymentActiveProductDocument> findByCodeCredit(String codeCredit);

}

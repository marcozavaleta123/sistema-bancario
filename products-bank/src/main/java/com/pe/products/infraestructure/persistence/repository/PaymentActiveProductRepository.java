package com.pe.products.infraestructure.persistence.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.pe.products.infraestructure.persistence.document.PaymentActiveProductDocument;

public interface PaymentActiveProductRepository extends ReactiveMongoRepository<PaymentActiveProductDocument, String> {

}

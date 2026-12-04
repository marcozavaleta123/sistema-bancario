package com.pe.products.infraestructure.persistence.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.pe.products.infraestructure.persistence.document.ActiveProductDocument;

public interface ActiveProductRepository extends ReactiveMongoRepository<ActiveProductDocument, String> {

}

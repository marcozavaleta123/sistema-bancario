package com.pe.products.infraestructure.persistence.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.pe.products.infraestructure.persistence.document.TransferPassiveProductDocument;

public interface TransferPassiveProductRepository extends ReactiveMongoRepository<TransferPassiveProductDocument, String> {
	
}

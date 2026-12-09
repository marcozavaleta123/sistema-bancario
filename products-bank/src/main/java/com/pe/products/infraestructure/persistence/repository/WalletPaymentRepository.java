package com.pe.products.infraestructure.persistence.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.pe.products.infraestructure.persistence.document.WalletPaymentDocument;

public interface WalletPaymentRepository extends ReactiveMongoRepository<WalletPaymentDocument, String> {
}

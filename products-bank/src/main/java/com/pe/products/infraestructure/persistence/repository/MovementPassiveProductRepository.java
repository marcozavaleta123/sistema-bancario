package com.pe.products.infraestructure.persistence.repository;

import java.time.LocalDateTime;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.pe.products.infraestructure.persistence.document.MovementPassiveProductDocument;

import reactor.core.publisher.Flux;

public interface MovementPassiveProductRepository extends ReactiveMongoRepository<MovementPassiveProductDocument, String> {

	Flux<MovementPassiveProductDocument> findByAccountNumberAndDateRegisterBetweenOrderByDateRegisterDesc(
			String accountNumber,
			LocalDateTime startDate,
			LocalDateTime endDate);
	
}

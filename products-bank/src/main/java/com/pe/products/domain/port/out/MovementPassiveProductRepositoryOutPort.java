package com.pe.products.domain.port.out;

import java.time.LocalDateTime;

import com.pe.products.domain.model.MovementPassiveProduct;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface MovementPassiveProductRepositoryOutPort {
	
	Mono<MovementPassiveProduct> save(MovementPassiveProduct movementPassiveProduct);
	
	Flux<MovementPassiveProduct> getMovementsByAccountNumber(String accountNumber, LocalDateTime startDate, LocalDateTime endDate);

}

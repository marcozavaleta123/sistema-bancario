package com.pe.products.infraestructure.adapter.out.persistence;

import java.time.LocalDateTime;

import org.springframework.stereotype.Repository;

import com.pe.products.domain.model.MovementPassiveProduct;
import com.pe.products.domain.port.out.MovementPassiveProductRepositoryOutPort;
import com.pe.products.infraestructure.mapper.MovementPassiveMapper;
import com.pe.products.infraestructure.persistence.document.MovementPassiveProductDocument;
import com.pe.products.infraestructure.persistence.repository.MovementPassiveProductRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class MovementPassiveProductRepositoryAdapter implements MovementPassiveProductRepositoryOutPort {
	
	private final MovementPassiveProductRepository movementPassiveProductRepository;

	@Override
	public Mono<MovementPassiveProduct> save(MovementPassiveProduct movementPassiveProduct) {
		MovementPassiveProductDocument document = MovementPassiveMapper.movementToDocument(movementPassiveProduct);
		return movementPassiveProductRepository.save(document).map(MovementPassiveMapper::documentToMovement);
	}

	@Override
	public Flux<MovementPassiveProduct> getMovementsByAccountNumber(String accountNumber, LocalDateTime startDate, LocalDateTime endDate) {
		return movementPassiveProductRepository.findByAccountNumberAndDateRegisterBetweenOrderByDateRegisterDesc(accountNumber, startDate, endDate)
				.map(MovementPassiveMapper::documentToMovement);
	}

}

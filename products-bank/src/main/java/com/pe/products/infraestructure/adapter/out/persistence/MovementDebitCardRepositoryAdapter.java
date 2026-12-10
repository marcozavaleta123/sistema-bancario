package com.pe.products.infraestructure.adapter.out.persistence;

import org.springframework.stereotype.Repository;

import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.domain.port.out.MovementDebitCardRepositoryOutPort;
import com.pe.products.infraestructure.mapper.MovementDebitCardMapper;
import com.pe.products.infraestructure.persistence.repository.MovementDebitCardRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class MovementDebitCardRepositoryAdapter implements MovementDebitCardRepositoryOutPort {

	private final MovementDebitCardRepository movementDebitCardRepository;

	@Override
	public Mono<MovementDebitCard> save(MovementDebitCard movement) {
		return movementDebitCardRepository.save(MovementDebitCardMapper.movementToDocument(movement))
				.map(MovementDebitCardMapper::documentToMovement);
	}

	@Override
	public Flux<MovementDebitCard> findLastTenByNumberDebitCard(String numberDebitCard) {
		return movementDebitCardRepository
				.findTop10ByNumberDebitCardOrderByMovementDateDesc(numberDebitCard)
				.map(MovementDebitCardMapper::documentToMovement);
	}
}

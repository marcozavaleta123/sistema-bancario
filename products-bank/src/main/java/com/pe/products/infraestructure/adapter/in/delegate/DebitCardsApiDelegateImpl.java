package com.pe.products.infraestructure.adapter.in.delegate;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.pe.products.api.DebitCardsApiDelegate;
import com.pe.products.api.dto.DebitCardRequest;
import com.pe.products.api.dto.MessageResponse;
import com.pe.products.api.dto.MovementDebitCardRequest;
import com.pe.products.api.dto.MovementDebitCardResponse;
import com.pe.products.domain.model.DebitCardRegistrationResult;
import com.pe.products.domain.model.MovementDebitCardResult;
import com.pe.products.domain.port.in.DebitCardUseCase;
import com.pe.products.domain.port.in.MovementDebitCardUseCase;
import com.pe.products.infraestructure.mapper.DebitCardMapper;
import com.pe.products.infraestructure.mapper.MovementDebitCardMapper;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class DebitCardsApiDelegateImpl implements DebitCardsApiDelegate {

	private final DebitCardUseCase debitCardUseCase;
	private final MovementDebitCardUseCase movementDebitCardUseCase;

	@Override
	public Mono<ResponseEntity<MessageResponse>> createDebitCard(
			Mono<DebitCardRequest> debitCardRequest, ServerWebExchange exchange) {
		return debitCardRequest
				.map(DebitCardMapper::requestToDebitCard)
				.flatMap(debitCardUseCase::register)
				.map(this::toResponse);
	}

	@Override
	public Mono<ResponseEntity<MessageResponse>> createDebitCardMovement(
			Mono<MovementDebitCardRequest> movementRequest, ServerWebExchange exchange) {
		return movementRequest
				.map(MovementDebitCardMapper::requestToMovement)
				.flatMap(movementDebitCardUseCase::publish)
				.map(this::toMovementResponse);
	}

	@Override
	public Mono<ResponseEntity<Flux<MovementDebitCardResponse>>> getLastTenDebitCardMovements(
			String numberDebitCard, ServerWebExchange exchange) {
		Flux<MovementDebitCardResponse> movements = movementDebitCardUseCase.findLastTenByNumberDebitCard(numberDebitCard)
				.map(MovementDebitCardMapper::movementToResponse);
		return Mono.just(ResponseEntity.ok(movements));
	}

	private ResponseEntity<MessageResponse> toMovementResponse(MovementDebitCardResult result) {
		HttpStatus status = switch (result.status()) {
			case SAVED -> HttpStatus.CREATED;
			case PROCESSING_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
		};
		return ResponseEntity.status(status).body(new MessageResponse().message(result.message()));
	}

	private ResponseEntity<MessageResponse> toResponse(DebitCardRegistrationResult result) {
		HttpStatus status = switch (result.status()) {
			case REGISTERED -> HttpStatus.CREATED;
			case ALREADY_EXISTS -> HttpStatus.CONFLICT;
			case ACCOUNT_NOT_FOUND -> HttpStatus.NOT_FOUND;
			case PROCESSING_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
		};
		return ResponseEntity.status(status).body(new MessageResponse().message(result.message()));
	}
}

package com.pe.products.infraestructure.adapter.in.delegate;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.pe.products.api.DebitCardsApiDelegate;
import com.pe.products.api.dto.DebitCardRequest;
import com.pe.products.api.dto.MessageResponse;
import com.pe.products.domain.model.DebitCardRegistrationResult;
import com.pe.products.domain.port.in.DebitCardUseCase;
import com.pe.products.infraestructure.mapper.DebitCardMapper;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class DebitCardsApiDelegateImpl implements DebitCardsApiDelegate {

	private final DebitCardUseCase debitCardUseCase;

	@Override
	public Mono<ResponseEntity<MessageResponse>> createDebitCard(
			Mono<DebitCardRequest> debitCardRequest, ServerWebExchange exchange) {
		return debitCardRequest
				.map(DebitCardMapper::requestToDebitCard)
				.flatMap(debitCardUseCase::register)
				.map(this::toResponse);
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

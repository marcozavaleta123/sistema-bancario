package com.pe.products.infraestructure.adapter.in.delegate;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.pe.products.api.PassiveProductsApiDelegate;
import com.pe.products.api.dto.MessageResponse;
import com.pe.products.api.dto.MovementPassiveProductRequest;
import com.pe.products.api.dto.PassiveProductRequest;
import com.pe.products.api.dto.PassiveProductMovementsResponse;
import com.pe.products.api.dto.PassiveProductResponse;
import com.pe.products.api.dto.TransferPassiveProductRequest;
import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.port.in.MovementPassiveProductUseCase;
import com.pe.products.domain.port.in.PassiveProductUseCase;
import com.pe.products.domain.port.in.TransferPassiveProductUseCase;
import com.pe.products.infraestructure.mapper.MovementPassiveMapper;
import com.pe.products.infraestructure.mapper.PassiveProductMapper;
import com.pe.products.infraestructure.mapper.TransferPassiveProductMapper;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class PassiveProductApiDelegateImpl implements PassiveProductsApiDelegate {

	private final PassiveProductUseCase passiveProductUseCase;
	private final MovementPassiveProductUseCase movementPassiveProductUseCase;
	private final TransferPassiveProductUseCase transferPassiveProductUseCase;
	
	@Override
	public Mono<ResponseEntity<MessageResponse>> createPassiveProduct(Mono<PassiveProductRequest> passiveProductRequest,
	        ServerWebExchange exchange) {
		 return passiveProductRequest.flatMap(request -> createPassiveProductInternal(request));
	}

	@Override
	public Mono<ResponseEntity<Flux<PassiveProductResponse>>> getPassiveProduct(
			String numberDocumentClient, ServerWebExchange exchange) {
		Flux<PassiveProductResponse> products = passiveProductUseCase
				.findByNumberDocumentClient(numberDocumentClient)
				.map(PassiveProductMapper::passiveToResponse);
		return Mono.just(ResponseEntity.ok(products));
	}
	
	@Override
	public Mono<ResponseEntity<MessageResponse>> createPassiveMovement(Mono<MovementPassiveProductRequest> movementPassiveProductRequest,
	        ServerWebExchange exchange) {
		return movementPassiveProductRequest
				.map(MovementPassiveMapper::requestToPassiveMovement)
				.flatMap(movementPassiveProductUseCase::createMovement)
				.map(message -> new MessageResponse().message(message))
				.map(ResponseEntity::ok);
		
	}

	@Override
	public Mono<ResponseEntity<MessageResponse>> createPassiveTransfer(
			Mono<TransferPassiveProductRequest> transferPassiveProductRequest, ServerWebExchange exchange) {
		return transferPassiveProductRequest
				.map(TransferPassiveProductMapper::requestToTransfer)
				.flatMap(transferPassiveProductUseCase::transfer)
				.map(message -> ResponseEntity.status(HttpStatus.CREATED)
						.body(new MessageResponse().message(message)));
	}
	
	@Override
	public Mono<ResponseEntity<PassiveProductMovementsResponse>> getMovementsByAccountNumber(String accountNumber,
	        LocalDateTime startDate,
	        LocalDateTime endDate,
	        ServerWebExchange exchange) {
		return passiveProductUseCase.findByAccountNumber(accountNumber)
				.flatMap(passiveProduct -> movementPassiveProductUseCase.getMovementsByAccountNumber(accountNumber, startDate, endDate)
						.map(MovementPassiveMapper::movementToResponse)
						.collectList()
						.map(movements -> new PassiveProductMovementsResponse()
								.passiveProduct(PassiveProductMapper.passiveToResponse(passiveProduct))
								.movements(movements))
						.map(ResponseEntity::ok))
				.switchIfEmpty(Mono.just(ResponseEntity.<PassiveProductMovementsResponse>notFound().build()));
	}
	
	private Mono<ResponseEntity<MessageResponse>> createPassiveProductInternal(
			PassiveProductRequest request) {
		PassiveProduct passiveProduct = PassiveProductMapper.requestToPassiveProduct(request);

	    return passiveProductUseCase.create(passiveProduct)
	    		.map(message -> new MessageResponse().message(message))
	            .map(ResponseEntity::ok);
	}
	
}

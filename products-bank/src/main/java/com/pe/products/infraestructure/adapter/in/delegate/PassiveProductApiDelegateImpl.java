package com.pe.products.infraestructure.adapter.in.delegate;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.pe.products.api.PassiveProductsApiDelegate;
import com.pe.products.api.dto.MessageResponse;
import com.pe.products.api.dto.MovementPassiveProductRequest;
import com.pe.products.api.dto.MovementPassiveProductResponseListInner;
import com.pe.products.api.dto.PassiveProductRequest;
import com.pe.products.api.dto.TransferPassiveProductRequest;
import com.pe.products.application.service.MovementPassiveProductService;
import com.pe.products.application.service.PassiveProductService;
import com.pe.products.domain.model.PassiveProduct;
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

	private final PassiveProductService passiveProductService;
	private final MovementPassiveProductService movementPassiveProductService;
	private final TransferPassiveProductUseCase transferPassiveProductUseCase;
	
	@Override
	public Mono<ResponseEntity<MessageResponse>> createPassiveProduct(Mono<PassiveProductRequest> passiveProductRequest,
	        ServerWebExchange exchange) {
		 return passiveProductRequest.flatMap(request -> createPassiveProductInternal(request));
	}
	
	@Override
	public Mono<ResponseEntity<MessageResponse>> createPassiveMovement(Mono<MovementPassiveProductRequest> movementPassiveProductRequest,
	        ServerWebExchange exchange) {
		return movementPassiveProductRequest
				.map(MovementPassiveMapper::requestToPassiveMovement)
				.flatMap(movementPassiveProductService::createMovement)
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
	public Mono<ResponseEntity<Flux<MovementPassiveProductResponseListInner>>> getMovementsByAccountNumber(String accountNumber,
	        LocalDateTime startDate,
	        LocalDateTime endDate,
	        ServerWebExchange exchange) {
		Flux<MovementPassiveProductResponseListInner> movements = movementPassiveProductService
				.getMovementsByAccountNumber(accountNumber, startDate, endDate)
				.map(movement -> new MovementPassiveProductResponseListInner()
						.accountNumber(movement.getAccountNumber())
						.typeMovement(movement.getTypeMovement())
						.amount(movement.getAmount())
						.previousBalance(movement.getPreviousBalance())
						.newBalance(movement.getNewBalance())
						.dateRegister(movement.getDateRegister()));
		return Mono.just(ResponseEntity.ok(movements));
	}
	
	private Mono<ResponseEntity<MessageResponse>> createPassiveProductInternal(
			PassiveProductRequest request) {
		PassiveProduct passiveProduct = PassiveProductMapper.requestToPassiveProduct(request);

	    return passiveProductService.create(passiveProduct)
	    		.map(message -> new MessageResponse().message(message))
	            .map(ResponseEntity::ok);
	}
	
}

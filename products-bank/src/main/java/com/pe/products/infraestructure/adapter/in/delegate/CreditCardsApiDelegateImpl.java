package com.pe.products.infraestructure.adapter.in.delegate;

import com.pe.products.api.CreditCardsApiDelegate;
import com.pe.products.api.dto.ConsumeCreditCardRequest;
import com.pe.products.api.dto.ConsumerCreditCardResponse;
import com.pe.products.api.dto.CreditCardRequest;
import com.pe.products.api.dto.MessageResponse;
import com.pe.products.domain.model.ConsumerCreditCard;
import com.pe.products.domain.model.CreditCard;
import com.pe.products.domain.port.in.ConsumerCreditCardUseCase;
import com.pe.products.domain.port.in.CreditCardUseCase;
import com.pe.products.infraestructure.mapper.ConsumerCreditCardMapper;
import com.pe.products.infraestructure.mapper.CreditCardMapper;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class CreditCardsApiDelegateImpl implements CreditCardsApiDelegate {
	
	private final CreditCardUseCase creditCardUseCase;
	private final ConsumerCreditCardUseCase consumerCreditCardUseCase;
	
	public Mono<ResponseEntity<MessageResponse>> createCreditCard(Mono<CreditCardRequest> creditCardRequest,
	        ServerWebExchange exchange) {
		return creditCardRequest.flatMap(request -> createCreditCardInternal(request));
	}
	
	public Mono<ResponseEntity<MessageResponse>> consumeCreditCard(Mono<ConsumeCreditCardRequest> consumeCreditCardRequest,
	        ServerWebExchange exchange) {
		return consumeCreditCardRequest.flatMap(request -> createConsumerCreditCardInternal(request));
	}

	@Override
	public Mono<ResponseEntity<Flux<ConsumerCreditCardResponse>>> getLastTenConsumerCreditCardMovements(
			String numberCreditCard, ServerWebExchange exchange) {
		Flux<ConsumerCreditCardResponse> consumers = consumerCreditCardUseCase
				.findLastTenByNumberCreditCard(numberCreditCard)
				.map(ConsumerCreditCardMapper::consumerToResponse);
		return Mono.just(ResponseEntity.ok(consumers));
	}
	
	private Mono<ResponseEntity<MessageResponse>> createCreditCardInternal(
			CreditCardRequest request) {
		CreditCard creditCard = CreditCardMapper.requestToCreditCard(request);

	    return creditCardUseCase.create(creditCard)
	    		.map(message -> new MessageResponse().message(message))
	            .map(ResponseEntity::ok);
	}
	
	private Mono<ResponseEntity<MessageResponse>> createConsumerCreditCardInternal(
			ConsumeCreditCardRequest request) {
		ConsumerCreditCard consumer = ConsumerCreditCardMapper.requestToConsumer(request);

	    return consumerCreditCardUseCase.create(consumer)
	    		.map(message -> new MessageResponse().message(message))
	            .map(ResponseEntity::ok);
	}

}

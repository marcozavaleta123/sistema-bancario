package com.pe.products.infraestructure.adapter.in.delegate;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.pe.products.api.ActiveProductsApiDelegate;
import com.pe.products.api.dto.ActiveProductRequest;
import com.pe.products.api.dto.ActiveProductPaymentsResponse;
import com.pe.products.api.dto.ActiveProductResponse;
import com.pe.products.api.dto.MessageResponse;
import com.pe.products.api.dto.PaymentActiveProductRequest;
import com.pe.products.domain.model.ActiveProduct;
import com.pe.products.domain.model.PaymentActiveProduct;
import com.pe.products.domain.port.in.ActiveProductUseCase;
import com.pe.products.domain.port.in.PaymentActiveProductUseCase;
import com.pe.products.infraestructure.mapper.ActiveProductMapper;
import com.pe.products.infraestructure.mapper.PaymentActiveProductMapper;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ActiveProductApiDelegateImpl implements ActiveProductsApiDelegate {
	
	private final ActiveProductUseCase activeProductUseCase;
	private final PaymentActiveProductUseCase paymentActiveProductUseCase;

	@Override
	public Mono<ResponseEntity<Flux<ActiveProductResponse>>> getActiveProducts(
			String numberDocumentClient, ServerWebExchange exchange) {
		Flux<ActiveProductResponse> products = activeProductUseCase.findByNumberDocumentClient(numberDocumentClient)
				.map(ActiveProductMapper::activeToResponse);
		return Mono.just(ResponseEntity.ok(products));
	}

	@Override
	public Mono<ResponseEntity<Flux<ActiveProductPaymentsResponse>>> getActiveProductPayments(
			String numberDocumentClient, ServerWebExchange exchange) {
		Flux<ActiveProductPaymentsResponse> products = activeProductUseCase
				.findByNumberDocumentClient(numberDocumentClient)
				.concatMap(activeProduct -> paymentActiveProductUseCase
						.findByCodeCredit(activeProduct.getCodeCredit())
						.map(PaymentActiveProductMapper::paymentToResponse)
						.collectList()
						.map(payments -> new ActiveProductPaymentsResponse()
								.activeProduct(ActiveProductMapper.activeToResponse(activeProduct))
								.paymentActiveProducts(payments)));
		return Mono.just(ResponseEntity.ok(products));
	}
	
	public Mono<ResponseEntity<MessageResponse>> createActiveProduct(Mono<ActiveProductRequest> activeProductRequest,
	        ServerWebExchange exchange) {
		return activeProductRequest.flatMap(request -> createActiveProductInternal(request));
	}
	
	public Mono<ResponseEntity<MessageResponse>> paymentActiveProduct(Mono<PaymentActiveProductRequest> paymentActiveProductRequest,
	        ServerWebExchange exchange) {
		return paymentActiveProductRequest.flatMap(request -> paymentActiveProductInternal(request));
	}
	
	private Mono<ResponseEntity<MessageResponse>> createActiveProductInternal(
			ActiveProductRequest request) {
		ActiveProduct activeProduct = ActiveProductMapper.requestToActiveProduct(request);

	    return activeProductUseCase.create(activeProduct)
	    		.map(message -> new MessageResponse().message(message))
	            .map(ResponseEntity::ok);
	}
	
	private Mono<ResponseEntity<MessageResponse>> paymentActiveProductInternal(
			PaymentActiveProductRequest request) {
		PaymentActiveProduct payment = PaymentActiveProductMapper.requestToPayment(request);
		
		return paymentActiveProductUseCase.processPayment(payment)
				.map(message -> new MessageResponse().message(message))
				.map(ResponseEntity::ok);
	}

}

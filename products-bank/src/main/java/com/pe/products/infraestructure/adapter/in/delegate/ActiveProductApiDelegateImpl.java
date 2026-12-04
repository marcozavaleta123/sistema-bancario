package com.pe.products.infraestructure.adapter.in.delegate;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.pe.products.api.ActiveProductsApiDelegate;
import com.pe.products.api.dto.ActiveProductRequest;
import com.pe.products.api.dto.MessageResponse;
import com.pe.products.domain.model.ActiveProduct;
import com.pe.products.domain.port.in.ActiveProductUseCase;
import com.pe.products.infraestructure.mapper.ActiveProductMapper;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ActiveProductApiDelegateImpl implements ActiveProductsApiDelegate {
	
	private final ActiveProductUseCase activeProductUseCase;
	
	public Mono<ResponseEntity<MessageResponse>> createActiveProduct(Mono<ActiveProductRequest> activeProductRequest,
	        ServerWebExchange exchange) {
		return activeProductRequest.flatMap(request -> createActiveProductInternal(request));
	}
	
	private Mono<ResponseEntity<MessageResponse>> createActiveProductInternal(
			ActiveProductRequest request) {
		ActiveProduct activeProduct = ActiveProductMapper.requestToActiveProduct(request);

	    return activeProductUseCase.create(activeProduct)
	    		.map(message -> new MessageResponse().message(message))
	            .map(ResponseEntity::ok);
	}

}

package com.pe.products.infraestructure.adapter.in.delegate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;

import com.pe.products.api.dto.TransferPassiveProductRequest;
import com.pe.products.application.service.MovementPassiveProductService;
import com.pe.products.application.service.PassiveProductService;
import com.pe.products.domain.model.TransferPassiveProduct;
import com.pe.products.domain.port.in.TransferPassiveProductUseCase;

import reactor.core.publisher.Mono;

class PassiveProductApiDelegateImplTest {
/**
	@Test
	void createPassiveTransferPersistsRequestAndReturnsCreated() {
		PassiveProductService passiveProductService = mock(PassiveProductService.class);
		MovementPassiveProductService movementService = mock(MovementPassiveProductService.class);
		TransferPassiveProductUseCase transferUseCase = mock(TransferPassiveProductUseCase.class);
		PassiveProductApiDelegateImpl delegate = new PassiveProductApiDelegateImpl(
				passiveProductService, movementService, transferUseCase);
		TransferPassiveProductRequest request = new TransferPassiveProductRequest(
				"source-account", "destination-account", new BigDecimal("25.50"));
		when(transferUseCase.transfer(any(TransferPassiveProduct.class)))
				.thenReturn(Mono.just("La transferencia se registró correctamente"));

		var response = delegate.createPassiveTransfer(Mono.just(request), mock(ServerWebExchange.class)).block();

		ArgumentCaptor<TransferPassiveProduct> captor = ArgumentCaptor.forClass(TransferPassiveProduct.class);
		verify(transferUseCase).transfer(captor.capture());
		assertEquals("source-account", captor.getValue().getAccountNumber1());
		assertEquals("destination-account", captor.getValue().getAccountNumber2());
		assertEquals(new BigDecimal("25.50"), captor.getValue().getAmount());
		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertEquals("La transferencia se registró correctamente", response.getBody().getMessage());
	}**/
}

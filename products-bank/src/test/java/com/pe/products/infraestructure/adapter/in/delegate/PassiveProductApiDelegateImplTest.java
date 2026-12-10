package com.pe.products.infraestructure.adapter.in.delegate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;

import com.pe.products.api.dto.PassiveProductResponse;
import com.pe.products.api.dto.TransferPassiveProductRequest;
import com.pe.products.application.service.MovementPassiveProductService;
import com.pe.products.domain.model.MovementPassiveProduct;
import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.model.TransferPassiveProduct;
import com.pe.products.domain.port.in.MovementPassiveProductUseCase;
import com.pe.products.domain.port.in.PassiveProductUseCase;
import com.pe.products.domain.port.in.TransferPassiveProductUseCase;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

class PassiveProductApiDelegateImplTest {
	@Test
	void getPassiveProductReturnsProductsForTheDocumentNumber() {
		PassiveProductUseCase passiveProductUseCase = mock(PassiveProductUseCase.class);
		PassiveProductApiDelegateImpl delegate = new PassiveProductApiDelegateImpl(
				passiveProductUseCase,
				mock(MovementPassiveProductService.class),
				mock(TransferPassiveProductUseCase.class));
		PassiveProduct product = PassiveProduct.builder()
				.clientType("P")
				.accountType("A")
				.accountNumber("456")
				.numberDocumentClient("123")
				.balance(new BigDecimal("25.50"))
				.build();
		when(passiveProductUseCase.findByNumberDocumentClient("123")).thenReturn(Flux.just(product));

		var response = delegate.getPassiveProduct("123", mock(ServerWebExchange.class)).block();
		PassiveProductResponse responseProduct = response.getBody().blockFirst();

		verify(passiveProductUseCase).findByNumberDocumentClient("123");
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals("PERSONAL", responseProduct.getClientType());
		assertEquals("A", responseProduct.getAccountType());
		assertEquals("456", responseProduct.getAccountNumber());
		assertEquals("123", responseProduct.getNumberDocumentClient());
		assertEquals(new BigDecimal("25.50"), responseProduct.getBalance());
	}

	@Test
	void getMovementsByAccountNumberReturnsProductAndMovementList() {
		PassiveProductUseCase passiveProductUseCase = mock(PassiveProductUseCase.class);
		MovementPassiveProductUseCase movementUseCase = mock(MovementPassiveProductUseCase.class);
		PassiveProductApiDelegateImpl delegate = new PassiveProductApiDelegateImpl(
				passiveProductUseCase,
				movementUseCase,
				mock(TransferPassiveProductUseCase.class));
		LocalDateTime startDate = LocalDateTime.of(2026, 1, 1, 0, 0);
		LocalDateTime endDate = LocalDateTime.of(2026, 1, 31, 23, 59);
		LocalDateTime dateRegister = LocalDateTime.of(2026, 1, 10, 12, 0);
		PassiveProduct product = PassiveProduct.builder()
				.clientType("P")
				.accountType("A")
				.accountNumber("456")
				.numberDocumentClient("123")
				.balance(new BigDecimal("75"))
				.build();
		MovementPassiveProduct movement = MovementPassiveProduct.builder()
				.accountNumber("456")
				.typeMovement("D")
				.amount(new BigDecimal("25"))
				.previousBalance(new BigDecimal("100"))
				.newBalance(new BigDecimal("75"))
				.dateRegister(dateRegister)
				.build();
		when(passiveProductUseCase.findByAccountNumber("456")).thenReturn(Mono.just(product));
		when(movementUseCase.getMovementsByAccountNumber("456", startDate, endDate))
				.thenReturn(Flux.just(movement));

		var response = delegate.getMovementsByAccountNumber(
				"456", startDate, endDate, mock(ServerWebExchange.class)).block();

		verify(passiveProductUseCase).findByAccountNumber("456");
		verify(movementUseCase).getMovementsByAccountNumber("456", startDate, endDate);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals("456", response.getBody().getPassiveProduct().getAccountNumber());
		assertEquals(1, response.getBody().getMovements().size());
		assertEquals("456", response.getBody().getMovements().get(0).getAccountNumber());
		assertEquals("D", response.getBody().getMovements().get(0).getTypeMovement());
		assertEquals(new BigDecimal("25"), response.getBody().getMovements().get(0).getAmount());
		assertEquals(new BigDecimal("100"), response.getBody().getMovements().get(0).getPreviousBalance());
		assertEquals(new BigDecimal("75"), response.getBody().getMovements().get(0).getNewBalance());
		assertEquals(dateRegister, response.getBody().getMovements().get(0).getDateRegister());
	}

	@Test
	void getMovementsByAccountNumberReturnsNotFoundWhenAccountDoesNotExist() {
		PassiveProductUseCase passiveProductUseCase = mock(PassiveProductUseCase.class);
		MovementPassiveProductUseCase movementUseCase = mock(MovementPassiveProductUseCase.class);
		PassiveProductApiDelegateImpl delegate = new PassiveProductApiDelegateImpl(
				passiveProductUseCase,
				movementUseCase,
				mock(TransferPassiveProductUseCase.class));
		LocalDateTime startDate = LocalDateTime.of(2026, 1, 1, 0, 0);
		LocalDateTime endDate = LocalDateTime.of(2026, 1, 31, 23, 59);
		when(passiveProductUseCase.findByAccountNumber("missing")).thenReturn(Mono.empty());

		var response = delegate.getMovementsByAccountNumber(
				"missing", startDate, endDate, mock(ServerWebExchange.class)).block();

		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
	}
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

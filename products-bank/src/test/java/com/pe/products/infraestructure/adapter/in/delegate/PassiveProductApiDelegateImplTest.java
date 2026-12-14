package com.pe.products.infraestructure.adapter.in.delegate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;

import com.pe.products.domain.model.MovementPassiveProduct;
import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.port.in.MovementPassiveProductUseCase;
import com.pe.products.domain.port.in.PassiveProductUseCase;
import com.pe.products.domain.port.in.TransferPassiveProductUseCase;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class PassiveProductApiDelegateImplTest {

	@Mock
	private PassiveProductUseCase passiveProductUseCase;

	@Mock
	private MovementPassiveProductUseCase movementUseCase;

	@Mock
	private TransferPassiveProductUseCase transferPassiveProductUseCase;

	@Mock
	private ServerWebExchange exchange;

	@InjectMocks
	private PassiveProductApiDelegateImpl delegate;

	@Test
	void getPassiveProductReturnsProductsForTheDocumentNumber() {
		// Given
		PassiveProduct product = PassiveProduct.builder()
				.clientType("P")
				.accountType("A")
				.accountNumber("456")
				.numberDocumentClient("123")
				.balance(new BigDecimal("25.50"))
				.build();
		when(passiveProductUseCase.findByNumberDocumentClient("123")).thenReturn(Flux.just(product));

		// When & Then
		StepVerifier.create(delegate.getPassiveProduct("123", exchange))
				.assertNext(response -> {
					assertEquals(HttpStatus.OK, response.getStatusCode());
					assertNotNull(response.getBody());

					StepVerifier.create(response.getBody())
							.assertNext(responseProduct -> {
								assertEquals("PERSONAL", responseProduct.getClientType());
								assertEquals("A", responseProduct.getAccountType());
								assertEquals("456", responseProduct.getAccountNumber());
								assertEquals("123", responseProduct.getNumberDocumentClient());
								assertEquals(new BigDecimal("25.50"), responseProduct.getBalance());
							})
							.verifyComplete();
				})
				.verifyComplete();

		verify(passiveProductUseCase).findByNumberDocumentClient("123");
		verifyNoInteractions(movementUseCase, transferPassiveProductUseCase);
	}

	@Test
	void getMovementsByAccountNumberReturnsProductAndMovementList() {
		// Given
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

		// When & Then
		StepVerifier.create(delegate.getMovementsByAccountNumber("456", startDate, endDate, exchange))
				.assertNext(response -> {
					assertEquals(HttpStatus.OK, response.getStatusCode());
					assertNotNull(response.getBody());
					assertEquals("456", response.getBody().getPassiveProduct().getAccountNumber());
					assertEquals(1, response.getBody().getMovements().size());

					var item = response.getBody().getMovements().get(0);
					assertEquals("456", item.getAccountNumber());
					assertEquals("D", item.getTypeMovement());
					assertEquals(new BigDecimal("25"), item.getAmount());
					assertEquals(new BigDecimal("100"), item.getPreviousBalance());
					assertEquals(new BigDecimal("75"), item.getNewBalance());
					assertEquals(dateRegister, item.getDateRegister());
				})
				.verifyComplete();

		verify(passiveProductUseCase).findByAccountNumber("456");
		verify(movementUseCase).getMovementsByAccountNumber("456", startDate, endDate);
		verifyNoInteractions(transferPassiveProductUseCase);
	}

	@Test
	void getMovementsByAccountNumberReturnsNotFoundWhenAccountDoesNotExist() {
		// Given
		LocalDateTime startDate = LocalDateTime.of(2026, 1, 1, 0, 0);
		LocalDateTime endDate = LocalDateTime.of(2026, 1, 31, 23, 59);
		when(passiveProductUseCase.findByAccountNumber("missing")).thenReturn(Mono.empty());

		// When & Then
		StepVerifier.create(delegate.getMovementsByAccountNumber("missing", startDate, endDate, exchange))
				.assertNext(response -> assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode()))
				.verifyComplete();

		verify(movementUseCase, never()).getMovementsByAccountNumber(anyString(), any(), any());
		verifyNoInteractions(transferPassiveProductUseCase);
	}
}

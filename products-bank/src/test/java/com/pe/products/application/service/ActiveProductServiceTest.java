package com.pe.products.application.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.products.domain.model.ActiveProduct;
import com.pe.products.domain.port.out.ActiveProductRepositoryOutPort;
import com.pe.products.domain.port.out.ClientBankOutPort;

import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ActiveProductServiceTest {

	@Mock
	private ActiveProductRepositoryOutPort repositoryOutPort;

	@Mock
	private ClientBankOutPort clientBankOutPort;

	@InjectMocks
	private ActiveProductService service;

	@Test
	void findByNumberDocumentClientDelegatesToRepositoryOutputPort() {
		ActiveProduct product = ActiveProduct.builder()
				.numberDocumentClient("123")
				.codeCredit("123456789101112")
				.creditType("P")
				.amountCredits(new BigDecimal("100"))
				.amountPaid(new BigDecimal("25"))
				.dateEnd(LocalDate.of(2027, 1, 1))
				.build();
		when(repositoryOutPort.findByNumberDocumentClient("123")).thenReturn(Flux.just(product));

		StepVerifier.create(service.findByNumberDocumentClient("123"))
				.expectNext(product)
				.verifyComplete();

		verify(repositoryOutPort).findByNumberDocumentClient("123");
	}
}

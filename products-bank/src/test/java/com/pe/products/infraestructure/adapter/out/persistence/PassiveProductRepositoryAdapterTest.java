package com.pe.products.infraestructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.pe.products.infraestructure.persistence.repository.PassiveProductRepository;

import reactor.core.publisher.Mono;

class PassiveProductRepositoryAdapterTest {
	@Test
	void assignDebitCardNumberIfUnassignedUpdatesMatchingAccountAndClient() {
		PassiveProductRepository repository = mock(PassiveProductRepository.class);
		PassiveProductRepositoryAdapter adapter = new PassiveProductRepositoryAdapter(repository);
		when(repository.assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456"))
				.thenReturn(Mono.just(1L));

		Long updatedCount = adapter.assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456").block();

		assertEquals(1L, updatedCount);
		verify(repository).assignDebitCardNumberIfUnassigned("123456", "123", "1234567890123456");
	}
}

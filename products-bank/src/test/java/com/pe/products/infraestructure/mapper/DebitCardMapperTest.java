package com.pe.products.infraestructure.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.pe.products.api.dto.DebitCardRequest;

class DebitCardMapperTest {

	@Test
	void requestToDebitCardGeneratesANumberAndMapsRequestFields() {
		var debitCard = DebitCardMapper.requestToDebitCard(
				new DebitCardRequest("123", "123456"));

		assertEquals("123", debitCard.getNumberDocumentClient());
		assertEquals("123456", debitCard.getAccountNumber());
		assertTrue(debitCard.getNumberDebitCard().matches("[1-9][0-9]{15}"));
	}
}

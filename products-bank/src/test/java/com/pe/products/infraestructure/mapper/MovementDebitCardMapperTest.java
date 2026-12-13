package com.pe.products.infraestructure.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.pe.products.api.dto.MovementDebitCardRequest;

class MovementDebitCardMapperTest {

	@Test
	void requestToMovementSetsWithdrawalType() {
		var movement = MovementDebitCardMapper.requestToMovement(
				new MovementDebitCardRequest("123", new BigDecimal("10"), "abc"));

		assertEquals("123", movement.getNumberDebitCard());
		assertEquals("PAGO", movement.getTypeMovement());
		assertEquals(new BigDecimal("10"), movement.getAmount());
		assertEquals("abc", movement.getDescription());
	}
}

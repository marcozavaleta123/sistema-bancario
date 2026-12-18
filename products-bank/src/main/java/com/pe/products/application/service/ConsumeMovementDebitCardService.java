package com.pe.products.application.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.model.MovementDebitCard;
import com.pe.products.domain.port.in.ConsumeMovementDebitCardUseCase;
import com.pe.products.domain.port.in.PassiveProductUseCase;
import com.pe.products.domain.port.out.MovementDebitCardRepositoryOutPort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConsumeMovementDebitCardService implements ConsumeMovementDebitCardUseCase {

	private final MovementDebitCardRepositoryOutPort movementDebitCardRepositoryOutPort;
	private final PassiveProductUseCase passiveProductUseCase;

	@Override
	public Mono<Void> consume(MovementDebitCard movement) {
		return passiveProductUseCase.findByNumberDebitCard(movement.getNumberDebitCard())
				.flatMap(m -> {
					BigDecimal balance = m.getBalance().subtract(movement.getAmount());
					if(balance.compareTo(BigDecimal.ZERO) < 0) {
						return Mono.error(new AppException("No cuentas con saldo suficiente para realizar esta operación"));
					}
					m.setBalance(balance);
					return passiveProductUseCase.updateBalanceByAccountNumber(m.getAccountNumber(), balance)
                             .then(movementDebitCardRepositoryOutPort.save(movement));
				}).then();
	}

}

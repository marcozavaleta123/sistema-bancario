package com.pe.products.application.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;

import org.springframework.stereotype.Service;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.enums.TypeMoventPassiveProductEnum;
import com.pe.products.domain.model.MovementPassiveProduct;
import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.port.in.MovementPassiveProductUseCase;
import com.pe.products.domain.port.in.PassiveProductUseCase;
import com.pe.products.domain.port.out.MovementPassiveProductRepositoryOutPort;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class MovementPassiveProductService implements MovementPassiveProductUseCase {
	
	
	private final MovementPassiveProductRepositoryOutPort movementRepositoryOutPort;
	private final PassiveProductUseCase passiveProductUseCase;
	
	@Override
	public Mono<String> createMovement(MovementPassiveProduct movement) {
		return passiveProductUseCase.findByAccountNumber(movement.getAccountNumber())
				.switchIfEmpty(Mono.error(new AppException("La cuenta bancaria : " + movement.getAccountNumber() + " no existe")))
				.flatMap(passiveProduct -> getMovementsByAccountNumberBetweenDate(passiveProduct, movement));
	}
	
	@Override
	public Flux<MovementPassiveProduct> getMovementsByAccountNumber(String accountNumber, LocalDateTime startDate,
			LocalDateTime endDate) {
		return movementRepositoryOutPort.getMovementsByAccountNumber(accountNumber, startDate, endDate);
	}
	
	private Mono<String> getMovementsByAccountNumberBetweenDate(PassiveProduct passiveProduct, MovementPassiveProduct movement) {
		LocalDateTime startDate = LocalDate.now().withDayOfMonth(1).atStartOfDay();
		LocalDateTime endDate = LocalDate.now().with(TemporalAdjusters.lastDayOfMonth()).atTime(LocalTime.MAX);
		return getMovementsByAccountNumber(movement.getAccountNumber(), startDate, endDate)
				.count().flatMap(count -> validateConditions(passiveProduct, movement, count.intValue()));
	}
	
	private Mono<String> validateConditions(PassiveProduct passiveProduct, MovementPassiveProduct movement, int countMovements){
		countMovements = countMovements + 1;
		if (passiveProduct.getMaximumMonthlyMovements() != -1 && countMovements >= passiveProduct.getMaximumMonthlyMovements()) {
			return Mono.error(new AppException("Se ha alcanzado el límite de movimientos mensuales para la cuenta bancaria : "
					+ movement.getAccountNumber()));
		}
		
		BigDecimal newBalance = passiveProduct.getBalance();
		BigDecimal previousBalance = newBalance;
		
		if(movement.getTypeMovement().equals(TypeMoventPassiveProductEnum.R.name())) {
			newBalance = newBalance.subtract(movement.getAmount());
			if(newBalance.compareTo(BigDecimal.ZERO) < 0) {
				return Mono.error(new AppException("No cuentas con saldo suficiente para realizar este retiro"));
			}
		}else {
			newBalance = newBalance.add(movement.getAmount());
		}
				
		if(countMovements > passiveProduct.getMaxCommissionFreeTransactions()) {
			BigDecimal comission = newBalance.multiply(passiveProduct.getComissionTransactions());
			newBalance = newBalance.subtract(comission);
		}
		
		movement.setPreviousBalance(previousBalance);
		movement.setNewBalance(newBalance);
		passiveProduct.setBalance(newBalance);
		
		return passiveProductUseCase.updateBalanceByAccountNumber(movement.getAccountNumber(), newBalance)
				.switchIfEmpty(Mono.error(new AppException("No se pudo actualizar el balance de la cuenta bancaria : "
						+ movement.getAccountNumber())))
				.flatMap(updatedProduct -> saveMovement(passiveProduct, movement));
	}
	
	private Mono<String> saveMovement(PassiveProduct passiveProduct, MovementPassiveProduct movement) {
		return passiveProductUseCase.updateBalanceByAccountNumber(passiveProduct.getAccountNumber(), passiveProduct.getBalance())
				.then(movementRepositoryOutPort.save(movement))
				.map(savedMovement -> "El " + savedMovement.getTypeMovement() + " de : "
						+ savedMovement.getAmount() + " S/ asociado a la cuenta bancaria :"
						+ savedMovement.getAccountNumber() + " ha sido procesado correctamente");
	}

}

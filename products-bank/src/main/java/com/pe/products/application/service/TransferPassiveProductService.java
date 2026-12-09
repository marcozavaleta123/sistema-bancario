package com.pe.products.application.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.model.TransferPassiveProduct;
import com.pe.products.domain.port.in.PassiveProductUseCase;
import com.pe.products.domain.port.in.TransferPassiveProductUseCase;
import com.pe.products.domain.port.out.TransferPassiveProductRepositoryOutPort;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class TransferPassiveProductService implements TransferPassiveProductUseCase {

	private final TransferPassiveProductRepositoryOutPort transferPassiveProductRepositoryOutPort;
	private final PassiveProductUseCase passiveProductUseCase;

	@Override
	public Mono<String> transfer(TransferPassiveProduct transfer) {
		return passiveProductUseCase.findByAccountNumber(transfer.getAccountNumber1())
				.switchIfEmpty(Mono.error(new AppException("La cuenta bancaria emisora no existe")))
				.flatMap(sender -> passiveProductUseCase.findByAccountNumber(transfer.getAccountNumber2())
						.switchIfEmpty(Mono.error(new AppException("La cuenta bancaria receptora no existe")))
						.flatMap(receiver -> save(sender, receiver, transfer))
						)
				.map(savedTransfer -> "La transferencia se registró correctamente");
	}
	
	private Mono<TransferPassiveProduct> save(PassiveProduct t1, PassiveProduct t2, TransferPassiveProduct transfer){
		BigDecimal newBalance1 = t1.getBalance().subtract(transfer.getAmount());
		if (newBalance1.compareTo(BigDecimal.ZERO) < 0) {
			return Mono.error(new AppException("No tienes suficiente saldo para esta transferencia"));
		}

		BigDecimal newBalance2 = t2.getBalance().add(transfer.getAmount());
		
		transfer.setOperation("ENVIÓ");
		
		return passiveProductUseCase.updateBalanceByAccountNumber(t1.getAccountNumber(), newBalance1)
				.then(passiveProductUseCase.updateBalanceByAccountNumber(t2.getAccountNumber(), newBalance2))
				.then(transferPassiveProductRepositoryOutPort.save(transfer))
				.then(saveTransferReceiver(transfer));
	}
	
	private Mono<TransferPassiveProduct> saveTransferReceiver(TransferPassiveProduct transfer){
		transfer.setOperation("RECIBIÓ");
		String accountNumber1 = transfer.getAccountNumber2();
		String accountNumber2 = transfer.getAccountNumber1();
		transfer.setAccountNumber1(accountNumber1);
		transfer.setAccountNumber2(accountNumber2);
		
		return transferPassiveProductRepositoryOutPort.save(transfer);
	}
}

package com.pe.products.application.service;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.domain.port.in.ConsumeWalletPaymentUseCase;
import com.pe.products.domain.port.in.MobileWalletUseCase;
import com.pe.products.domain.port.out.WalletPaymentRepositoryOutPort;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class WalletPaymentEventService implements ConsumeWalletPaymentUseCase {

	private static final Logger LOGGER = LoggerFactory.getLogger(WalletPaymentEventService.class);
	private final WalletPaymentRepositoryOutPort walletPaymentRepositoryOutPort;
	private final MobileWalletUseCase mobileWalletUseCase;

	@Override
	public Mono<Void> consume(MobileWalletPayment walletPayment) {
		return mobileWalletUseCase.findByCellular(walletPayment.getCellular1())
				.switchIfEmpty(Mono.error(new AppException("El célular emisor no existe")))
				.flatMap(wallet1 -> mobileWalletUseCase
						.findByCellular(walletPayment.getCellular2())
						.switchIfEmpty(Mono.error(new AppException("El célular receptor no existe")))
						.flatMap(wallet2 -> save(wallet1, wallet2, walletPayment)))
				.doOnSuccess(ignored -> LOGGER.info("Persisted wallet payment event in MongoDB"));
	}

	public Mono<Void> save(MobileWallet wallet1, MobileWallet wallet2, MobileWalletPayment walletPayment) {
		BigDecimal newBalance1 = wallet1.getBalance().subtract(walletPayment.getAmount());
		if (newBalance1.compareTo(BigDecimal.ZERO) < 0) {
			return Mono.error(new AppException("No tienes suficiente saldo para esta transferencia"));
		}

		BigDecimal newBalance2 = wallet2.getBalance().add(walletPayment.getAmount());
		
		walletPayment.setOperation("ENVIÓ");

		return mobileWalletUseCase.updateBalance(wallet1.getCellular(), newBalance1)
				.then(mobileWalletUseCase.updateBalance(wallet2.getCellular(), newBalance2))
				.then(walletPaymentRepositoryOutPort.save(walletPayment))
				.then(savePaymentReceiver(walletPayment));
	}
	
	private Mono<Void> savePaymentReceiver(MobileWalletPayment walletPayment){
		walletPayment.setOperation("RECIBIÓ");
		String cellular1 = walletPayment.getCellular2();
		String cellular2 = walletPayment.getCellular1();
		walletPayment.setCellular1(cellular1);
		walletPayment.setCellular2(cellular2);
		
		return walletPaymentRepositoryOutPort.save(walletPayment);
	}
}

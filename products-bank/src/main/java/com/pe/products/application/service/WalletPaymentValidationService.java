package com.pe.products.application.service;

import java.util.Objects;

import org.springframework.stereotype.Service;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.domain.port.in.MobileWalletUseCase;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class WalletPaymentValidationService {

	private final MobileWalletUseCase mobileWalletUseCase;

	public Mono<Void> validate(MobileWalletPayment walletPayment) {
		if (walletPayment.getCellular1().equals(walletPayment.getCellular2())) {
			return Mono.error(new AppException("El celular emisor y receptor deben ser diferentes"));
		}

		return mobileWalletUseCase.findByCellular(walletPayment.getCellular1())
				.switchIfEmpty(Mono.error(new AppException("El célular emisor no existe")))
				.flatMap(sender -> mobileWalletUseCase.findByCellular(walletPayment.getCellular2())
						.switchIfEmpty(Mono.error(new AppException("El célular receptor no existe"))))
				.then();
	}
}

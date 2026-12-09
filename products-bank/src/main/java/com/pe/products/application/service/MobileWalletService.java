package com.pe.products.application.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.enums.TypeDocumentWalletEnum;
import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.model.MobileWalletRegistrationResult;
import com.pe.products.domain.port.in.MobileWalletUseCase;
import com.pe.products.domain.port.out.MobileWalletRepositoryOutPort;
import com.pe.products.domain.port.out.WalletEventPublisherOutPort;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class MobileWalletService implements MobileWalletUseCase {

	private final WalletEventPublisherOutPort walletEventPublisherOutPort;
	private final MobileWalletRepositoryOutPort mobileWalletRepositoryOutPort;

	@Override
	public Mono<MobileWalletRegistrationResult> register(MobileWallet mobileWallet) {
		TypeDocumentWalletEnum.fromCode(mobileWallet.getDocumentType());

		return findByNumberDocument(mobileWallet.getNumberDocument())
				.flatMap(existing -> Mono.<MobileWalletRegistrationResult>error(new AppException("El número de documento ingresado ya se encuentra registrado")))
				.switchIfEmpty(Mono.defer(() -> {
					return findByCellular(mobileWallet.getCellular())
					.flatMap(existing -> Mono.<MobileWalletRegistrationResult>error(new AppException("El célular ingresado ya se encuentra registrado")))
					.switchIfEmpty(Mono.defer(() -> walletEventPublisherOutPort.publish(mobileWallet)));
				}));
	}

	@Override
	public Mono<MobileWallet> findByCellular(String cellular) {
		return mobileWalletRepositoryOutPort.findByCellular(cellular);
	}

	@Override
	public Mono<Long> updateBalance(String cellular, BigDecimal balance) {
		return mobileWalletRepositoryOutPort.updateBalance(cellular, balance);
	}

	@Override
	public Mono<MobileWallet> findByNumberDocument(String numberDocument) {
		return mobileWalletRepositoryOutPort.findByNumberDocument(numberDocument);
	}
}

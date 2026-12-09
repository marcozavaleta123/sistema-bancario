package com.pe.products.domain.port.in;

import java.math.BigDecimal;

import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.model.MobileWalletRegistrationResult;

import reactor.core.publisher.Mono;

public interface MobileWalletUseCase {

	Mono<MobileWalletRegistrationResult> register(MobileWallet mobileWallet);

	Mono<MobileWallet> findByCellular(String cellular);
	
	Mono<MobileWallet> findByNumberDocument(String numberDocument);
	
	Mono<Long> updateBalance(String cellular, BigDecimal balance);
}

package com.pe.products.domain.port.out;

import java.math.BigDecimal;

import com.pe.products.domain.model.MobileWallet;

import reactor.core.publisher.Mono;

public interface MobileWalletRepositoryOutPort {

	Mono<Void> save(MobileWallet mobileWallet);

	Mono<MobileWallet> findByCellular(String cellular);
	
	Mono<MobileWallet> findByNumberDocument(String numberDocument);
	
	Mono<Long> updateBalance(String cellular, BigDecimal balance);
}

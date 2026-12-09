package com.pe.products.domain.port.out;

import com.pe.products.domain.model.MobileWalletPayment;

import reactor.core.publisher.Mono;

public interface WalletPaymentRepositoryOutPort {

	Mono<Void> save(MobileWalletPayment walletPayment);
}

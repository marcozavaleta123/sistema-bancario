package com.pe.products.domain.port.in;

import com.pe.products.domain.model.MobileWalletPayment;

import reactor.core.publisher.Mono;

public interface ConsumeWalletPaymentUseCase {

	Mono<Void> consume(MobileWalletPayment walletPayment);
}

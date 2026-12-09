package com.pe.products.domain.port.in;

import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.domain.model.WalletPaymentResult;

import reactor.core.publisher.Mono;

public interface WalletPaymentUseCase {

	Mono<WalletPaymentResult> register(MobileWalletPayment walletPayment);
}

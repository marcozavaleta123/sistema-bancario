package com.pe.products.domain.port.out;

import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.domain.model.WalletPaymentResult;

import reactor.core.publisher.Mono;

public interface WalletPaymentEventPublisherOutPort {

	Mono<WalletPaymentResult> publish(MobileWalletPayment walletPayment);
}

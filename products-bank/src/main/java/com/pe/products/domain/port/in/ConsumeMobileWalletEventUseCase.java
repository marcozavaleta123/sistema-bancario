package com.pe.products.domain.port.in;

import com.pe.products.domain.model.MobileWallet;

import reactor.core.publisher.Mono;

public interface ConsumeMobileWalletEventUseCase {

	Mono<Void> consume(MobileWallet mobileWallet);
}

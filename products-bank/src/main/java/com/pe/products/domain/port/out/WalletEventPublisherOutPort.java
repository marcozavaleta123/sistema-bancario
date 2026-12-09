package com.pe.products.domain.port.out;

import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.model.MobileWalletRegistrationResult;

import reactor.core.publisher.Mono;

public interface WalletEventPublisherOutPort {

	Mono<MobileWalletRegistrationResult> publish(MobileWallet mobileWallet);
}

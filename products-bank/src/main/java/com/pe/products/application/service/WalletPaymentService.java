package com.pe.products.application.service;

import org.springframework.stereotype.Service;

import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.domain.model.WalletPaymentResult;
import com.pe.products.domain.port.in.WalletPaymentUseCase;
import com.pe.products.domain.port.out.WalletPaymentEventPublisherOutPort;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class WalletPaymentService implements WalletPaymentUseCase {

	private final WalletPaymentEventPublisherOutPort walletPaymentEventPublisherOutPort;
	private final WalletPaymentValidationService walletPaymentValidationService;

	@Override
	public Mono<WalletPaymentResult> register(MobileWalletPayment walletPayment) {
		return walletPaymentValidationService.validate(walletPayment)
				.then(walletPaymentEventPublisherOutPort.publish(walletPayment));
	}
}

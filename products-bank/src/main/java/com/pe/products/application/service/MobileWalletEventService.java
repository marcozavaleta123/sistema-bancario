package com.pe.products.application.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.port.in.ConsumeMobileWalletEventUseCase;
import com.pe.products.domain.port.out.MobileWalletRepositoryOutPort;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class MobileWalletEventService implements ConsumeMobileWalletEventUseCase {

	private static final Logger LOGGER = LoggerFactory.getLogger(MobileWalletEventService.class);
	private final MobileWalletRepositoryOutPort mobileWalletRepositoryOutPort;

	@Override
	public Mono<Void> consume(MobileWallet mobileWallet) {
		return mobileWalletRepositoryOutPort.save(mobileWallet)
				.doOnSuccess(ignored -> LOGGER.info("Persisted mobile wallet event in MongoDB"));
	}
}

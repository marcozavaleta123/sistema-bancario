package com.pe.products.infraestructure.adapter.out.persistence;

import java.math.BigDecimal;

import org.springframework.stereotype.Repository;

import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.port.out.MobileWalletRepositoryOutPort;
import com.pe.products.infraestructure.mapper.MobileWalletMapper;
import com.pe.products.infraestructure.persistence.repository.MobileWalletRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class MobileWalletRepositoryAdapter implements MobileWalletRepositoryOutPort {

	private final MobileWalletRepository mobileWalletRepository;

	@Override
	public Mono<Void> save(MobileWallet mobileWallet) {
		return mobileWalletRepository.save(MobileWalletMapper.mobileWalletToDocument(mobileWallet))
				.then();
	}

	@Override
	public Mono<MobileWallet> findByCellular(String cellular) {
		return mobileWalletRepository.findByCellular(cellular)
				.map(MobileWalletMapper::documentToMobileWallet);
	}

	@Override
	public Mono<Long> updateBalance(String cellular, BigDecimal balance) {
		return mobileWalletRepository.updateBalance(cellular, balance);
	}

	@Override
	public Mono<MobileWallet> findByNumberDocument(String numberDocument) {
		return mobileWalletRepository.findByNumberDocument(numberDocument)
				.map(MobileWalletMapper::documentToMobileWallet);
	}
}

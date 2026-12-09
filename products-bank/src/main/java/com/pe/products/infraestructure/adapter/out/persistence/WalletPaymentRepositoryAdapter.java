package com.pe.products.infraestructure.adapter.out.persistence;

import org.springframework.stereotype.Repository;

import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.domain.port.out.WalletPaymentRepositoryOutPort;
import com.pe.products.infraestructure.mapper.WalletPaymentMapper;
import com.pe.products.infraestructure.persistence.repository.WalletPaymentRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class WalletPaymentRepositoryAdapter implements WalletPaymentRepositoryOutPort {

	private final WalletPaymentRepository walletPaymentRepository;

	@Override
	public Mono<Void> save(MobileWalletPayment walletPayment) {
		return walletPaymentRepository.save(WalletPaymentMapper.walletPaymentToDocument(walletPayment))
				.then();
	}
}

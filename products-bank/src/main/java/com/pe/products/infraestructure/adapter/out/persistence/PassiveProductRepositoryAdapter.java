package com.pe.products.infraestructure.adapter.out.persistence;

import java.math.BigDecimal;

import org.springframework.stereotype.Repository;

import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.port.out.PassiveProductRepositoryOutPort;
import com.pe.products.infraestructure.mapper.PassiveProductMapper;
import com.pe.products.infraestructure.persistence.document.PassiveProductDocument;
import com.pe.products.infraestructure.persistence.repository.PassiveProductRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class PassiveProductRepositoryAdapter implements PassiveProductRepositoryOutPort {
	
	private final PassiveProductRepository passiveProductRepository;
	
	@Override
	public Mono<PassiveProduct> save(PassiveProduct passiveProduct) {
		PassiveProductDocument document = PassiveProductMapper.passiveToDocument(passiveProduct);
		return passiveProductRepository.save(document).map(PassiveProductMapper::documentToPassive);
	}

	@Override
	public Mono<Long> countByNumberDocumentClientAndAccountType(String numberDocumentClient, String accountType) {
		return passiveProductRepository.countByNumberDocumentClientAndAccountType(numberDocumentClient, accountType);
	}

	@Override
	public Mono<PassiveProduct> findByAccountNumber(String accountNumber) {
		return passiveProductRepository.findByAccountNumber(accountNumber).map(PassiveProductMapper::documentToPassive);
	}

	@Override
	public Mono<Long> updateBalanceByAccountNumber(String accountNumber, BigDecimal balance) {
		return passiveProductRepository.updateBalanceByAccountNumber(accountNumber, balance);
	}

}

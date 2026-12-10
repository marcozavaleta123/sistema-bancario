package com.pe.products.infraestructure.adapter.out.persistence;

import java.math.BigDecimal;

import org.springframework.stereotype.Repository;

import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.port.out.PassiveProductRepositoryOutPort;
import com.pe.products.infraestructure.mapper.PassiveProductMapper;
import com.pe.products.infraestructure.persistence.document.PassiveProductDocument;
import com.pe.products.infraestructure.persistence.repository.PassiveProductRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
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
	public Flux<PassiveProduct> findByNumberDocumentClient(String numberDocumentClient) {
		return passiveProductRepository.findByNumberDocumentClient(numberDocumentClient)
				.map(PassiveProductMapper::documentToPassive);
	}

	@Override
	public Mono<PassiveProduct> findByNumberDebitCard(String numberDebitCard) {
		return passiveProductRepository.findByNumberDebitCard(numberDebitCard)
				.map(PassiveProductMapper::documentToPassive);
	}

	@Override
	public Mono<PassiveProduct> findByAccountNumberAndNumberDocumentClient(
			String accountNumber, String numberDocumentClient) {
		return passiveProductRepository.findByAccountNumberAndNumberDocumentClient(accountNumber, numberDocumentClient)
				.map(PassiveProductMapper::documentToPassive);
	}

	@Override
	public Mono<Long> updateBalanceByAccountNumber(String accountNumber, BigDecimal balance) {
		return passiveProductRepository.updateBalanceByAccountNumber(accountNumber, balance);
	}

	@Override
	public Mono<Long> assignDebitCardNumberIfUnassigned(
			String accountNumber, String numberDocumentClient, String numberDebitCard) {
		return passiveProductRepository.assignDebitCardNumberIfUnassigned(
				accountNumber, numberDocumentClient, numberDebitCard);
	}

}

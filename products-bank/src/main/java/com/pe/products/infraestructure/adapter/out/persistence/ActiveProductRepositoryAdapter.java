package com.pe.products.infraestructure.adapter.out.persistence;

import java.math.BigDecimal;

import org.springframework.stereotype.Repository;

import com.pe.products.domain.model.ActiveProduct;
import com.pe.products.domain.port.out.ActiveProductRepositoryOutPort;
import com.pe.products.infraestructure.mapper.ActiveProductMapper;
import com.pe.products.infraestructure.persistence.document.ActiveProductDocument;
import com.pe.products.infraestructure.persistence.repository.ActiveProductRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class ActiveProductRepositoryAdapter implements ActiveProductRepositoryOutPort {
	
	private final ActiveProductRepository activeProductRepository;

	@Override
	public Mono<ActiveProduct> save(ActiveProduct activeProduct) {
		ActiveProductDocument document = ActiveProductMapper.activeToDocument(activeProduct);
		return activeProductRepository.save(document).map(ActiveProductMapper::documentToActive);
	}

	@Override
	public Flux<ActiveProduct> findByNumberDocumentClientAndCreditType(String numberDocumentClient, String creditType) {
		return activeProductRepository.findByNumberDocumentClientAndCreditType(numberDocumentClient, creditType)
				.map(ActiveProductMapper::documentToActive);
	}

	@Override
	public Mono<ActiveProduct> findByCodeCredit(String codeCredit) {
		return activeProductRepository.findByCodeCredit(codeCredit)
				.map(ActiveProductMapper::documentToActive);
	}

	@Override
	public Flux<ActiveProduct> findByNumberDocumentClient(String numberDocumentClient) {
		return activeProductRepository.findByNumberDocumentClient(numberDocumentClient)
				.map(ActiveProductMapper::documentToActive);
	}

	@Override
	public Mono<Long> updateAmountPaidByCodeCredit(String codeCredit, BigDecimal amountPaid) {
		return activeProductRepository.updateAmountPaidByCodeCredit(codeCredit, amountPaid);
	}

}

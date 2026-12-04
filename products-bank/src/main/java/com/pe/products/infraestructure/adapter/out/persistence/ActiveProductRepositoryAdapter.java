package com.pe.products.infraestructure.adapter.out.persistence;

import org.springframework.stereotype.Repository;

import com.pe.products.domain.model.ActiveProduct;
import com.pe.products.domain.port.out.ActiveProductRepositoryOutPort;
import com.pe.products.infraestructure.mapper.ActiveProductMapper;
import com.pe.products.infraestructure.persistence.document.ActiveProductDocument;
import com.pe.products.infraestructure.persistence.repository.ActiveProductRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class ActiveProductRepositoryAdapter implements ActiveProductRepositoryOutPort {
	
	private final ActiveProductRepository activeProductRepository;

	@Override
	public Mono<ActiveProduct> save(ActiveProduct activeProduct) {
		ActiveProductDocument document = ActiveProductMapper.activeToDocument(activeProduct);
		return activeProductRepository.save(document).map(ActiveProductMapper::documentToPassive);
	}

}

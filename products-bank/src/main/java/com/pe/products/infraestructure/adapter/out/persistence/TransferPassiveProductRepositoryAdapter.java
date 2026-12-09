package com.pe.products.infraestructure.adapter.out.persistence;

import org.springframework.stereotype.Repository;

import com.pe.products.domain.model.TransferPassiveProduct;
import com.pe.products.domain.port.out.TransferPassiveProductRepositoryOutPort;
import com.pe.products.infraestructure.mapper.TransferPassiveProductMapper;
import com.pe.products.infraestructure.persistence.repository.TransferPassiveProductRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class TransferPassiveProductRepositoryAdapter implements TransferPassiveProductRepositoryOutPort {

	private final TransferPassiveProductRepository transferPassiveProductRepository;

	@Override
	public Mono<TransferPassiveProduct> save(TransferPassiveProduct transferPassiveProduct) {
		return transferPassiveProductRepository
				.save(TransferPassiveProductMapper.transferToDocument(transferPassiveProduct))
				.map(TransferPassiveProductMapper::documentToTransfer);
	}
}

package com.pe.products.application.service;

import org.springframework.stereotype.Service;

import com.pe.products.domain.model.ActiveProduct;
import com.pe.products.domain.port.in.ActiveProductUseCase;
import com.pe.products.domain.port.out.ActiveProductRepositoryOutPort;
import com.pe.products.domain.port.out.ClientBankOutPort;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ActiveProductService implements ActiveProductUseCase {
	
	private final ActiveProductRepositoryOutPort activeProductRepositoryOutPort;
	private final ClientBankOutPort clientBankOutPort;

	@Override
	public Mono<String> create(ActiveProduct activeProduct) {
		return clientBankOutPort.findByNumberDocument(activeProduct.getNumberDocumentClient())
				.then(activeProductRepositoryOutPort.save(activeProduct))
				.map(savedActive -> "El crédito " + savedActive.getCreditType()
						+ " asociado al cliente cuyo número de documento es : "
						+ savedActive.getNumberDocumentClient() + " ha sido creado correctamente");
	}

}

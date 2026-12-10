package com.pe.products.infraestructure.adapter.out.persistence;

import org.springframework.stereotype.Repository;

import com.pe.products.domain.model.PaymentActiveProduct;
import com.pe.products.domain.port.out.PaymentActiveProductRepositoryOutPort;
import com.pe.products.infraestructure.mapper.PaymentActiveProductMapper;
import com.pe.products.infraestructure.persistence.document.PaymentActiveProductDocument;
import com.pe.products.infraestructure.persistence.repository.PaymentActiveProductRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class PaymentActiveProductAdapter implements PaymentActiveProductRepositoryOutPort {

	private final PaymentActiveProductRepository paymentActiveProductRepository;
	
	@Override
	public Mono<PaymentActiveProduct> processPayment(PaymentActiveProduct payment) {
		PaymentActiveProductDocument document = PaymentActiveProductMapper.paymentToDocument(payment);
		return paymentActiveProductRepository.save(document)
				.map(PaymentActiveProductMapper :: documentToPayment);
	}

	@Override
	public Flux<PaymentActiveProduct> findByCodeCredit(String codeCredit) {
		return paymentActiveProductRepository.findByCodeCredit(codeCredit)
				.map(PaymentActiveProductMapper::documentToPayment);
	}

}

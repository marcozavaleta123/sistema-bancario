package com.pe.products.infraestructure.adapter.out.persistence;

import java.math.BigDecimal;

import org.springframework.stereotype.Repository;

import com.pe.products.domain.model.CreditCard;
import com.pe.products.domain.port.out.CreditCardOutPort;
import com.pe.products.infraestructure.mapper.CreditCardMapper;
import com.pe.products.infraestructure.persistence.document.CreditCardDocument;
import com.pe.products.infraestructure.persistence.repository.CreditCardRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class CreditCardRepositoryAdapter implements CreditCardOutPort {
	
	private final CreditCardRepository creditCardRepository;
	
	@Override
	public Mono<CreditCard> findByNumberDocumentClient(String numberDocumentClient) {
		return creditCardRepository.findByNumberDocumentClient(numberDocumentClient)
				.map(CreditCardMapper :: documentToCreditCard);
	}

	@Override
	public Mono<CreditCard> save(CreditCard creditCard) {
		CreditCardDocument document = CreditCardMapper.creditCardToDocument(creditCard);
		return creditCardRepository.save(document).map(CreditCardMapper::documentToCreditCard);
	}

	@Override
	public Mono<CreditCard> findByNumberCreditCard(String numberCreditCard) {
		return creditCardRepository.findByNumberCreditCard(numberCreditCard)
				.map(CreditCardMapper :: documentToCreditCard);
	}

	@Override
	public Mono<Long> updateConsumerCreditCard(String numberCreditCard, BigDecimal consumerCurrent) {
		return creditCardRepository.updateConsumerCreditCard(numberCreditCard, consumerCurrent);
	}

}

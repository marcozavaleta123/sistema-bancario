package com.pe.products.infraestructure.adapter.out.persistence;

import org.springframework.stereotype.Repository;

import com.pe.products.domain.model.ConsumerCreditCard;
import com.pe.products.domain.port.out.ConsumerCreditCardRepositoryOutPort;
import com.pe.products.infraestructure.mapper.ConsumerCreditCardMapper;
import com.pe.products.infraestructure.persistence.document.ConsumerCreditCardDocument;
import com.pe.products.infraestructure.persistence.repository.ConsumerCreditCardRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class ConsumerCreditCardAdapter implements ConsumerCreditCardRepositoryOutPort {

	private final ConsumerCreditCardRepository consumerCreditCardRepository;

	@Override
	public Flux<ConsumerCreditCard> findLastTenByNumberCreditCard(String numberCreditCard) {
		return consumerCreditCardRepository.findTop10ByNumberCreditCardOrderByConsumerDateDesc(numberCreditCard)
				.map(ConsumerCreditCardMapper :: documentToConsumer);
	}

	@Override
	public Mono<ConsumerCreditCard> save(ConsumerCreditCard consumerCreditCard) {
		ConsumerCreditCardDocument document = ConsumerCreditCardMapper.consumerToDocument(consumerCreditCard);
		return consumerCreditCardRepository.save(document).map(ConsumerCreditCardMapper::documentToConsumer);
	}

}

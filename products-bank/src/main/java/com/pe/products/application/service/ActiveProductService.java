package com.pe.products.application.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.enums.CreditTypeActiveProductEnum;
import com.pe.products.domain.enums.TypeClientEnum;
import com.pe.products.domain.model.ActiveProduct;
import com.pe.products.domain.port.in.ActiveProductUseCase;
import com.pe.products.domain.port.out.ActiveProductRepositoryOutPort;
import com.pe.products.domain.port.out.ClientBankOutPort;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ActiveProductService implements ActiveProductUseCase {
	
	private final ActiveProductRepositoryOutPort activeProductRepositoryOutPort;
	private final ClientBankOutPort clientBankOutPort;
	
	@Override
	public Mono<String> create(ActiveProduct activeProduct) {
	    return clientBankOutPort.findByNumberDocument(activeProduct.getNumberDocumentClient())
	            .flatMap(clientBankDto -> validateCreditTypePerson(activeProduct.getNumberDocumentClient(), clientBankDto.getTypeClient())
	            .then(Mono.defer(() -> {
	                        activeProduct.setCreditType(clientBankDto.getTypeClient());
	                        return activeProductRepositoryOutPort.save(activeProduct);
	                    }))
	            )
	            .map(savedActive -> "Se creó el crédito solicitado y se le asignó el código: " + savedActive.getCodeCredit());
	}
	
	@Override
	public Mono<ActiveProduct> findByCodeCredit(String codeCredit) {
		return activeProductRepositoryOutPort.findByCodeCredit(codeCredit);
	}

	@Override
	public Flux<ActiveProduct> findByNumberDocumentClient(String numberDocumentClient) {
		return activeProductRepositoryOutPort.findByNumberDocumentClient(numberDocumentClient);
	}

	private Mono<Void> validateCreditTypePerson(String numberDocumentClient, String creditType) {
		if(creditType.equals(TypeClientEnum.P.name())) {
			return activeProductRepositoryOutPort.findByNumberDocumentClientAndCreditType(numberDocumentClient, creditType)
				    .count()
				    .flatMap(count -> {
		                if (count > 0) {
		                    return Mono.error(new AppException("El cliente ya tiene un crédito activo de tipo " + CreditTypeActiveProductEnum.fromCode(creditType).getValue()));
		                }
		                return Mono.empty();
		            });
		} else {
			
		}
		return Mono.empty();
	}

	@Override
	public Mono<Long> updateAmountPaidByCodeCredit(String codeCredit, BigDecimal amountPaid) {
		return activeProductRepositoryOutPort.updateAmountPaidByCodeCredit(codeCredit, amountPaid);
	}

}

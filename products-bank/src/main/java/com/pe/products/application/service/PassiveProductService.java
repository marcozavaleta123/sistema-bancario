package com.pe.products.application.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.enums.TypePassiveProductEnum;
import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.port.in.PassiveProductUseCase;
import com.pe.products.domain.port.out.ClientBankOutPort;
import com.pe.products.domain.port.out.PassiveProductRepositoryOutPort;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class PassiveProductService implements PassiveProductUseCase {

	private final PassiveProductRepositoryOutPort passiveProductRepositoryOutPort;
	private final ClientBankOutPort clientBankOutPort;
	
	@Override
	public Mono<String> create(PassiveProduct passiveProduct) {
		return clientBankOutPort.findByNumberDocument(passiveProduct.getNumberDocumentClient())
			.flatMap(clientBankDto -> {
				if(!passiveProduct.getAccountType().equals(TypePassiveProductEnum.P.name())) {
					return passiveProductRepositoryOutPort.countByNumberDocumentClientAndAccountType(passiveProduct.getNumberDocumentClient(), passiveProduct.getAccountType())
							.flatMap(count -> countAccountType(count, passiveProduct));
				} else {
					return save(passiveProduct);
				}	
		    });
	}
	
	private Mono<String> countAccountType(Long countAccountType, PassiveProduct passiveProduct) {
		if(countAccountType > 0) {
			return Mono.error(new AppException("El cliente cuyo número de documento es : "
		                          + passiveProduct.getNumberDocumentClient()
		                          + " solo puede tener una cuenta bancaria de tipo : "
		                          + TypePassiveProductEnum.fromCode(passiveProduct.getAccountType()).getValue()));
		}
		
		return save(passiveProduct);
	}

	private Mono<String> save(PassiveProduct passiveProduct) {
		return findByAccountNumber(passiveProduct.getAccountNumber())
				.flatMap(existingProduct -> Mono.<String>error(new AppException("El número de cuenta: "
						+ passiveProduct.getAccountNumber() + " ya se encuentra registrado en el sistema")))
				.switchIfEmpty(passiveProductRepositoryOutPort.save(passiveProduct)
				.map(savedPassive -> "El número de cuenta : "
								+ savedPassive.getAccountNumber() + " asociado al cliente cuyo número de documento es :"
								+ savedPassive.getNumberDocumentClient() + " ha sido creado correctamente")

				);
	}

	@Override
	public Mono<PassiveProduct> findByAccountNumber(String accountNumber) {
		return passiveProductRepositoryOutPort.findByAccountNumber(accountNumber);
	}

	@Override
	public Mono<Long> updateBalanceByAccountNumber(String accountNumber, BigDecimal balance) {
		return passiveProductRepositoryOutPort.updateBalanceByAccountNumber(accountNumber, balance);
	}

}

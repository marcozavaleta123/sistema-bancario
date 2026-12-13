package com.pe.products.application.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.enums.TypeClientEnum;
import com.pe.products.domain.exception.ModelException;
import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.model.Person;
import com.pe.products.domain.policy.PassiveProductPolicy;
import com.pe.products.domain.port.in.CreditCardUseCase;
import com.pe.products.domain.port.in.PassiveProductUseCase;
import com.pe.products.domain.port.out.ClientBankOutPort;
import com.pe.products.domain.port.out.PassiveProductRepositoryOutPort;
import com.pe.products.infraestructure.adapter.out.external.bank.dto.ClientBankDto;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class PassiveProductService implements PassiveProductUseCase {

	private final PassiveProductRepositoryOutPort passiveProductRepositoryOutPort;
	private final ClientBankOutPort clientBankOutPort;
	private final CreditCardUseCase creditCardUseCase;

	@Override
	public Mono<String> create(PassiveProduct passiveProduct) {
		return clientBankOutPort.findByNumberDocument(passiveProduct.getNumberDocumentClient())
				.flatMap(clientBankDto -> {
                          passiveProduct.setClientType(clientBankDto.getTypeClient());
                          return validateConditions(clientBankDto, passiveProduct)
                .then(save(passiveProduct));
});
	}

	private Mono<Void> validateConditions(ClientBankDto clientBankDto, PassiveProduct passiveProduct) {
		TypeClientEnum typeClient = TypeClientEnum.fromCode(clientBankDto.getTypeClient());
		String accountType = passiveProduct.getAccountType();
		String numberDocumentClient = passiveProduct.getNumberDocumentClient();

		return switch (typeClient) {
			case P -> conditionsPersonal(accountType, numberDocumentClient, typeClient.getValue());
			case E -> conditionsCompany(accountType, numberDocumentClient, passiveProduct.getHolders());
			case V -> conditionsVip(passiveProduct.getMinimumAmount()).then(validateCreditCardExists(numberDocumentClient));
			case PY -> validateCreditCardExists(numberDocumentClient);
		};
	}
	
	private Mono<Void> conditionsPersonal(String accountType, String numberDocumentClient, String dscTypeClient) {
		return passiveProductRepositoryOutPort.countByNumberDocumentClientAndAccountType(numberDocumentClient, accountType)
				.flatMap(count -> Mono.<Void>fromRunnable(() -> PassiveProductPolicy.validateAccountTypeLimit(count, accountType, numberDocumentClient, dscTypeClient))
						.onErrorMap(ModelException.class, ex -> new AppException(ex.getMessage())));
	}
	
	private Mono<Void> conditionsCompany(String accountType, String numberDocumentClient, List<Person> holders) {
		return Mono.<Void>fromRunnable(() -> PassiveProductPolicy.policyCompany(accountType, numberDocumentClient, holders))
				.onErrorMap(ModelException.class, ex -> new AppException(ex.getMessage()));
	}

	private Mono<Void> conditionsVip(BigDecimal minimumAmount) {
		return Mono.<Void>fromRunnable(() -> PassiveProductPolicy.policyVip(TypeClientEnum.V.name(), minimumAmount))
				.onErrorMap(ModelException.class, ex -> new AppException(ex.getMessage()));
	}

	private Mono<Void> validateCreditCardExists(String numberDocumentClient) {
		return creditCardUseCase.findByNumberDocumentClient(numberDocumentClient)
				.switchIfEmpty(Mono.error(new AppException("Para crear una cuenta asociada a un cliente VIP o PYME debe contar con una tarjeta de crédito")))
				.then();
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
	public Flux<PassiveProduct> findByNumberDocumentClient(String numberDocumentClient) {
		return clientBankOutPort.findByNumberDocument(numberDocumentClient)
				.thenMany(passiveProductRepositoryOutPort.findByNumberDocumentClient(numberDocumentClient));
	}

	@Override
	public Mono<PassiveProduct> findByNumberDebitCard(String numberDebitCard) {
		return passiveProductRepositoryOutPort.findByNumberDebitCard(numberDebitCard);
	}

	@Override
	public Mono<Long> updateBalanceByAccountNumber(String accountNumber, BigDecimal balance) {
		return passiveProductRepositoryOutPort.updateBalanceByAccountNumber(accountNumber, balance);
	}

}

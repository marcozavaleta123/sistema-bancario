package com.pe.products.domain.policy;

import java.math.BigDecimal;
import java.util.List;

import com.pe.products.domain.enums.TypePassiveProductEnum;
import com.pe.products.domain.exception.ModelException;
import com.pe.products.domain.model.Person;

public class PassiveProductPolicy {

	public static void policyCompany(String accountType, String numberDocumentClient, List<Person> holders) {
		TypePassiveProductEnum accountTypeEnum = TypePassiveProductEnum.fromCode(accountType);

		if (accountTypeEnum == TypePassiveProductEnum.P || accountTypeEnum == TypePassiveProductEnum.A) {
			throw new ModelException("El cliente empresarial cuyo número de documento es : "
					+ numberDocumentClient
					+ " no puede tener una cuenta bancaria de tipo : " + accountTypeEnum.getValue());
		}

		if (holders == null || holders.isEmpty()) {
			throw new ModelException("El cliente empresarial cuyo número de documento es : "
					+ numberDocumentClient + " debe tener al menos un titular en la cuenta bancaria");
		}
	}

	public static void validateAccountTypeLimit(
			long existingAccountCount,
			String accountType,
			String numberDocumentClient,
			String clientTypeDescription) {
		if (!TypePassiveProductEnum.P.name().equals(accountType) && existingAccountCount > 0) {
			throw new ModelException("El cliente de tipo " + clientTypeDescription
					+ " cuyo número de documento es : " + numberDocumentClient
					+ " solo puede tener una cuenta bancaria de tipo : "
					+ TypePassiveProductEnum.fromCode(accountType).getValue());
		}
	}
	
	public static void policyVip(String typeClient, BigDecimal minimumAmount) {
		if(minimumAmount == null || minimumAmount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new ModelException("Para crear una cuenta de ahorro para un personal VIP es necesario definir un monto minimo diario");
		}
	}

}

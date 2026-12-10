package com.pe.products.infraestructure.mapper;

import java.util.List;

import com.pe.products.api.dto.PassiveProductRequest;
import com.pe.products.api.dto.PassiveProductResponse;
import com.pe.products.api.dto.PersonRequest;
import com.pe.products.domain.enums.TypeClientEnum;
import com.pe.products.domain.enums.TypePassiveProductEnum;
import com.pe.products.domain.model.PassiveProduct;
import com.pe.products.domain.model.Person;
import com.pe.products.infraestructure.persistence.document.PassiveProductDocument;
import com.pe.products.infraestructure.util.RandomUtil;

public class PassiveProductMapper {
	
	public static PassiveProduct documentToPassive(PassiveProductDocument document) {
		return PassiveProduct.builder()
				.clientType(document.getClientType())
				.accountType(document.getAccountType().getValue())
				.accountNumber(document.getAccountNumber())
				.numberDocumentClient(document.getNumberDocumentClient())
				.numberDebitCard(document.getNumberDebitCard())
				.maintenanceFee(document.getMaintenanceFee())
				.maximumMonthlyMovements(document.getMaximumMonthlyMovements())
				.balance(document.getBalance())
				.minimumAmount(document.getMinimumAmount())
				.maxCommissionFreeTransactions(document.getMaxCommissionFreeTransactions())
				.comissionTransactions(document.getComissionTransactions())
				.holders(document.getHolders())
				.signatories(document.getSignatories())
				.dateRegister(document.getDateRegister())
				.build();
    }
	
	public static PassiveProductDocument passiveToDocument(PassiveProduct passiveProduct) {
		passiveProduct.applyBusinessRules();
		return PassiveProductDocument.builder()
				.clientType(passiveProduct.getClientType())
				.accountType(TypePassiveProductEnum.fromCode(passiveProduct.getAccountType()))
				.accountNumber(RandomUtil.generateAccountNumber())
				.numberDocumentClient(passiveProduct.getNumberDocumentClient())
				.numberDebitCard(passiveProduct.getNumberDebitCard())
				.maintenanceFee(passiveProduct.getMaintenanceFee())
				.maximumMonthlyMovements(passiveProduct.getMaximumMonthlyMovements())
				//.balance(passiveProduct.getBalance())
				.minimumAmount(passiveProduct.getMinimumAmount())
				.maxCommissionFreeTransactions(passiveProduct.getMaxCommissionFreeTransactions())
				.comissionTransactions(passiveProduct.getComissionTransactions())
				.holders(passiveProduct.getHolders())
				.signatories(passiveProduct.getSignatories())
				.build();
    }

	public static PassiveProduct requestToPassiveProduct(PassiveProductRequest request) {
		return PassiveProduct.builder()
				.accountType(request.getAccountType())
				.numberDocumentClient(request.getNumberDocumentClient())
				.maintenanceFee(request.getMaintenanceFee())
				.maximumMonthlyMovements(request.getMaximumMonthlyMovements())
				.minimumAmount(request.getMinimumAmount())
				.maxCommissionFreeTransactions(request.getMaxCommissionFreeTransactions())
				.comissionTransactions(request.getComissionTransactions())
				.holders(toPerson(request.getHolders()))
				.signatories(toPerson(request.getSignatories()))
				.build();
    }

	public static PassiveProductResponse passiveToResponse(PassiveProduct passiveProduct) {
		return new PassiveProductResponse()
				.clientType(TypeClientEnum.fromCode(passiveProduct.getClientType()).getValue())
				.accountType(passiveProduct.getAccountType())
				.accountNumber(passiveProduct.getAccountNumber())
				.numberDocumentClient(passiveProduct.getNumberDocumentClient())
				.numberDebitCard(passiveProduct.getNumberDebitCard())
				.balance(passiveProduct.getBalance());
	}

	private static List<Person> toPerson(List<PersonRequest> people) {
		return people.stream()
				.map(person -> Person.builder()
						.numberDocument(person.getNumberDocument())
						.name(person.getName())
						.build())
				.toList();
	}

}

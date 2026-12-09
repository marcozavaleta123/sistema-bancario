package com.pe.products.infraestructure.mapper;

import com.pe.products.api.dto.WalletRequest;
import com.pe.products.domain.model.MobileWallet;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MobileWalletKafkaEvent;
import com.pe.products.infraestructure.persistence.document.MobileWalletDocument;

public class MobileWalletMapper {

	public static MobileWallet requestToMobileWallet(WalletRequest request) {
		return MobileWallet.builder()
				.documentType(request.getDocumentType())
				.numberDocument(request.getNumberDocument())
				.firstName(request.getFirstName())
				.lastName(request.getLastName())
				.cellular(request.getCellular())
				.imei(request.getImei())
				.email(request.getEmail())
				.build();
	}

	public static MobileWallet kafkaEventToMobileWallet(MobileWalletKafkaEvent event) {
		return MobileWallet.builder()
				.documentType(event.getDocumentType())
				.numberDocument(event.getNumberDocument())
				.firstName(event.getFirstName())
				.lastName(event.getLastName())
				.cellular(event.getCellular())
				.imei(event.getImei())
				.email(event.getEmail())
				.build();
	}

	public static MobileWalletDocument mobileWalletToDocument(MobileWallet mobileWallet) {
		return MobileWalletDocument.builder()
				.documentType(mobileWallet.getDocumentType())
				.numberDocument(mobileWallet.getNumberDocument())
				.firstName(mobileWallet.getFirstName())
				.lastName(mobileWallet.getLastName())
				.cellular(mobileWallet.getCellular())
				.imei(mobileWallet.getImei())
				.email(mobileWallet.getEmail())
				.build();
	}

	public static MobileWallet documentToMobileWallet(MobileWalletDocument document) {
		return MobileWallet.builder()
				.documentType(document.getDocumentType())
				.numberDocument(document.getNumberDocument())
				.firstName(document.getFirstName())
				.lastName(document.getLastName())
				.cellular(document.getCellular())
				.imei(document.getImei())
				.email(document.getEmail())
				.balance(document.getBalance())
				.build();
	}

}

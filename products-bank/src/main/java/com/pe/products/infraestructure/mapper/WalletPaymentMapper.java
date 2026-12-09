package com.pe.products.infraestructure.mapper;

import com.pe.products.api.dto.PayWalletRequest;
import com.pe.products.domain.model.MobileWalletPayment;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.WalletPaymentKafkaEvent;
import com.pe.products.infraestructure.persistence.document.WalletPaymentDocument;

public class WalletPaymentMapper {

	public static MobileWalletPayment requestToWalletPayment(PayWalletRequest request) {
		return MobileWalletPayment.builder()
				.cellular1(request.getCellular1())
				.cellular2(request.getCellular2())
				.amount(request.getAmount())
				.description(request.getDescription())
				.build();
	}

	public static MobileWalletPayment kafkaEventToWalletPayment(WalletPaymentKafkaEvent event) {
		var builder = MobileWalletPayment.builder()
				.cellular1(event.getCellular1())
				.cellular2(event.getCellular2())
				.amount(event.getAmount())
				.description(event.getDescription());
		if (event.getDateRegister() != null) {
			builder.dateRegister(event.getDateRegister());
		}
		return builder.build();
	}

	public static WalletPaymentDocument walletPaymentToDocument(MobileWalletPayment walletPayment) {
		return WalletPaymentDocument.builder()
				.cellular1(walletPayment.getCellular1())
				.cellular2(walletPayment.getCellular2())
				.amount(walletPayment.getAmount())
				.description(walletPayment.getDescription())
				.operation(walletPayment.getOperation())
				.build();
	}
}

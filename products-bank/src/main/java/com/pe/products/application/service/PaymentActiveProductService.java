package com.pe.products.application.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.model.ActiveProduct;
import com.pe.products.domain.model.PaymentActiveProduct;
import com.pe.products.domain.port.in.ActiveProductUseCase;
import com.pe.products.domain.port.in.PaymentActiveProductUseCase;
import com.pe.products.domain.port.out.PaymentActiveProductRepositoryOutPort;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class PaymentActiveProductService implements PaymentActiveProductUseCase {
	
	private final ActiveProductUseCase activeProductUseCase;
	private final PaymentActiveProductRepositoryOutPort paymentActiveProductRepositoryOutPort;

	@Override
	public Mono<String> processPayment(PaymentActiveProduct paymentActiveProduct) {
		return activeProductUseCase.findByCodeCredit(paymentActiveProduct.getCodeCredit())
				.switchIfEmpty(Mono.error(new AppException("No se encontró un crédito activo con el código: " + paymentActiveProduct.getCodeCredit())))
				.flatMap(activeProduct -> savePaymentAmount(paymentActiveProduct, activeProduct))
				.map(savedPayment -> "Se procesó el pago del crédito con código: " + savedPayment.getCodeCredit());
	}

	@Override
	public Flux<PaymentActiveProduct> findByCodeCredit(String codeCredit) {
		return paymentActiveProductRepositoryOutPort.findByCodeCredit(codeCredit);
	}
	
	private Mono<PaymentActiveProduct> savePaymentAmount(PaymentActiveProduct paymentActiveProduct, ActiveProduct activeProduct) {
		BigDecimal newAmountPaid = activeProduct.getAmountPaid();
		newAmountPaid = newAmountPaid.add(paymentActiveProduct.getAmountPaid());
		BigDecimal reamainingBalance = activeProduct.getAmountCredits().subtract(newAmountPaid);
		
		if(newAmountPaid.compareTo(activeProduct.getAmountCredits()) > 0) {
			return Mono.error(new AppException("El monto a pagar excede el monto total del crédito con código: " + activeProduct.getCodeCredit()));
		}
		
		paymentActiveProduct.setCodeCredit(activeProduct.getCodeCredit());
		paymentActiveProduct.setReamainingBalance(reamainingBalance);
		paymentActiveProduct.setAmountPaid(newAmountPaid);
		
		return activeProductUseCase.updateAmountPaidByCodeCredit(activeProduct.getCodeCredit(), newAmountPaid)
				.then(Mono.defer(() -> paymentActiveProductRepositoryOutPort.processPayment(paymentActiveProduct)));
	}

}

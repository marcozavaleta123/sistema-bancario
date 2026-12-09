package com.pe.products.infraestructure.adapter.in.delegate;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.pe.products.api.MobileWalletYankiApiDelegate;
import com.pe.products.api.dto.MessageResponse;
import com.pe.products.api.dto.PayWalletRequest;
import com.pe.products.api.dto.WalletRequest;
import com.pe.products.domain.port.in.MobileWalletUseCase;
import com.pe.products.domain.port.in.WalletPaymentUseCase;
import com.pe.products.infraestructure.mapper.MobileWalletMapper;
import com.pe.products.infraestructure.mapper.WalletPaymentMapper;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class MobileWalletYankiApiDelegateImpl implements MobileWalletYankiApiDelegate {

	private final MobileWalletUseCase mobileWalletUseCase;
	private final WalletPaymentUseCase walletPaymentUseCase;

	@Override
	public Mono<ResponseEntity<MessageResponse>> createWallet(
			Mono<WalletRequest> walletRequest, ServerWebExchange exchange) {
		return walletRequest
				.flatMap(request -> mobileWalletUseCase.register(
						MobileWalletMapper.requestToMobileWallet(request)))
				.map(result -> ResponseEntity.status(
						result.registered() ? HttpStatus.CREATED : HttpStatus.INTERNAL_SERVER_ERROR)
						.body(new MessageResponse().message(result.message())));
	}

	@Override
	public Mono<ResponseEntity<MessageResponse>> payWallet(Mono<PayWalletRequest> payWalletRequest,
			ServerWebExchange exchange) {
		return payWalletRequest
				.flatMap(request -> walletPaymentUseCase.register(
						WalletPaymentMapper.requestToWalletPayment(request)))
				.map(result -> {
					HttpStatus status = switch (result.status()) {
						case SAVED -> HttpStatus.CREATED;
						case VALIDATION_ERROR -> HttpStatus.CONFLICT;
						case PROCESSING_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
					};
					return ResponseEntity.status(status).body(new MessageResponse().message(result.message()));
				});
	}
}

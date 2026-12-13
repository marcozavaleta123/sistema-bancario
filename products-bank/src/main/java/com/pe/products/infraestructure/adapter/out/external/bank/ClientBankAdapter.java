package com.pe.products.infraestructure.adapter.out.external.bank;

import java.util.concurrent.TimeoutException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreakerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.port.out.ClientBankOutPort;
import com.pe.products.infraestructure.adapter.out.external.bank.dto.ClientBankDto;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import reactor.core.publisher.Mono;

@Service
public class ClientBankAdapter implements ClientBankOutPort {

	private static final String CIRCUIT_BREAKER_NAME = "clientBank";

	private final WebClient webClient;
	private final ReactiveCircuitBreaker circuitBreaker;

	public ClientBankAdapter(@Value("${external.api.client-bank}") String apiClientBank,
			ReactiveCircuitBreakerFactory<?, ?> circuitBreakerFactory) {
		this.webClient = WebClient.builder()
				.baseUrl(apiClientBank)
				.build();
		this.circuitBreaker = circuitBreakerFactory.create(CIRCUIT_BREAKER_NAME);
	}

	@Override
	public Mono<ClientBankDto> findByNumberDocument(String numberDocument) {
		Mono<ClientBankDto> request = webClient.get()
				.uri(numberDocument)
				.retrieve()
				.onStatus(
						status -> status.value() == 404,
						response -> Mono.error(new ClientBankNotFoundException(numberDocument))
				)
				.onStatus(
						status -> status.is5xxServerError(),
						response -> Mono.error(new AppException("Error interno del api de clientes"))
				)
				.bodyToMono(ClientBankDto.class);

		return circuitBreaker.run(request, this::fallback);
	}

	private Mono<ClientBankDto> fallback(Throwable ex) {
		if (ex instanceof ClientBankNotFoundException) {
			return Mono.error(ex);
		}
		if (ex instanceof CallNotPermittedException) {
			return Mono.error(new AppException(
					"El api de clientes no está disponible temporalmente, intente más tarde"));
		}
		if (ex instanceof TimeoutException) {
			return Mono.error(new AppException(
					"El api de clientes no respondió dentro del tiempo límite"));
		}
		if (ex instanceof WebClientRequestException) {
			return Mono.error(new AppException(
					"No fue posible establecer conexión con el api de clientes"));
		}
		if (ex instanceof AppException) {
			return Mono.error(ex);
		}
		return Mono.error(new AppException("Error al consultar el api de clientes"));
	}

}

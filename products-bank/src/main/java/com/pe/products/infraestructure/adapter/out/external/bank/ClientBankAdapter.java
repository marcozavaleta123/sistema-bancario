package com.pe.products.infraestructure.adapter.out.external.bank;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import com.pe.products.application.exception.AppException;
import com.pe.products.domain.port.out.ClientBankOutPort;
import com.pe.products.infraestructure.adapter.out.external.bank.dto.ClientBankDto;

import reactor.core.publisher.Mono;

@Service
public class ClientBankAdapter implements ClientBankOutPort {
	
	private final WebClient webClient;
	
	public ClientBankAdapter(@Value("${external.api.client-bank}") String apiClientBank) {
        this.webClient = WebClient.builder()
                .baseUrl(apiClientBank)
                .build();
    }
	
	@Override
	public Mono<ClientBankDto> findByNumberDocument(String numberDocument) {
		return webClient.get()
				        .uri(numberDocument)
				        .retrieve()
				        .onStatus(
				                status -> status.value() == 404,
				                response -> Mono.error(new AppException("El cliente con número de documento : "
				                		+ numberDocument + " no se encuentra registrado en el sistema bancario"))
				                //response -> Mono.empty()
				         )
				        .onStatus(
				                status -> status.is5xxServerError(),
				                response -> Mono.error(new AppException("Error interno del api de clientes"))
				         )
				        .bodyToMono(ClientBankDto.class)
				        .onErrorMap(WebClientRequestException.class,
			                    ex -> new AppException("No fue posible establecer conexión con el api de clientes")
			                );
	}

}

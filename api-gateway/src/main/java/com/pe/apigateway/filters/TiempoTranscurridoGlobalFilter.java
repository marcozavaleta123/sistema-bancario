package com.pe.apigateway.filters;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class TiempoTranscurridoGlobalFilter implements GlobalFilter, Ordered {

	private static final Logger log = LoggerFactory.getLogger(TiempoTranscurridoGlobalFilter.class);

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		ServerHttpRequest request = exchange.getRequest();
		log.info("{} request enrutado a {}", request.getMethod(), request.getURI());
		long tiempoInicio = System.currentTimeMillis();

		return chain.filter(exchange).doFinally(signalType -> {
			long tiempoTranscurrido = System.currentTimeMillis() - tiempoInicio;
			log.info("Entrando a post filter");
			log.info("Tiempo transcurrido en segundos {} seg.", tiempoTranscurrido / 1000.0);
			log.info("Tiempo transcurrido en milisegundos {} ms.", tiempoTranscurrido);
		});
	}

	@Override
	public int getOrder() {
		return Ordered.HIGHEST_PRECEDENCE;
	}
}

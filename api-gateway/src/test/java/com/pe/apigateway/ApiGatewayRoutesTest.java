package com.pe.apigateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.core.env.Environment;

@SpringBootTest(
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {
				"spring.profiles.active=test",
				"spring.cloud.config.enabled=false",
				"spring.cloud.discovery.enabled=false",
				"eureka.client.enabled=false",
				"oauth.jwt.key=test-signing-key-with-at-least-32-bytes"
		})
class ApiGatewayRoutesTest {

	@Autowired
	private RouteDefinitionLocator routeDefinitionLocator;

	@Autowired
	private RouteLocator routeLocator;

	@Autowired
	private Environment environment;

	@Test
	void registersWithStableEurekaIdentityAndStatusUrl() {
		assertThat(environment.getProperty("eureka.instance.instance-id")).isEqualTo("api-gateway");
		assertThat(environment.getProperty("eureka.instance.status-page-url"))
				.isEqualTo("http://localhost:8090/actuator/info");
		assertThat(environment.getProperty("eureka.client.register-with-eureka", Boolean.class)).isTrue();
		assertThat(environment.getProperty("eureka.client.fetch-registry", Boolean.class)).isTrue();
	}

	@Test
	void loadsConfiguredRoutesAndPreservesLegacyPathAndHeaderHandling() {
		List<RouteDefinition> routes = routeDefinitionLocator.getRouteDefinitions().collectList().block();
		assertThat(routes).isNotNull();
		assertThat(routeLocator.getRoutes().collectList().block()).hasSize(3);

		Map<String, RouteDefinition> routesById = routes.stream()
				.collect(Collectors.toMap(RouteDefinition::getId, Function.identity()));

		assertThat(routesById.keySet()).containsExactlyInAnyOrder("oauth", "client", "product");
		assertPathAndPrefix(routesById.get("oauth"), "/api/security/**");
		assertPathAndPrefix(routesById.get("client"), "/api/client/**");
		assertPathAndPrefix(routesById.get("product"), "/api/product/**");
		assertThat(routesById.get("oauth").getUri().toString()).isEqualTo("lb://security-oauth");
		assertThat(routesById.get("client").getUri().toString()).isEqualTo("lb://clients-bank");
		assertThat(routesById.get("product").getUri().toString()).isEqualTo("lb://products-bank");

		assertThat(routesById.get("oauth").getFilters())
				.extracting("name")
				.contains("StripPrefix", "RemoveRequestHeader", "RemoveResponseHeader", "CircuitBreaker");
		assertThat(routesById.get("client").getFilters())
				.extracting("name")
				.contains("StripPrefix", "CircuitBreaker");
		assertThat(routesById.get("product").getFilters())
				.extracting("name")
				.contains("StripPrefix", "CircuitBreaker");
	}

	private void assertPathAndPrefix(RouteDefinition route, String path) {
		assertThat(route.getPredicates().stream()
				.filter(predicate -> predicate.getName().equals("Path"))
				.findFirst()
				.orElseThrow()
				.getArgs()).containsValue(path);
		assertThat(route.getFilters().stream()
				.filter(filter -> filter.getName().equals("StripPrefix"))
				.findFirst()
				.orElseThrow()
				.getArgs()).containsValue("2");
	}
}

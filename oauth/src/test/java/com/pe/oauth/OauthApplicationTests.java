package com.pe.oauth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@AutoConfigureMockMvc
@SpringBootTest(properties = {
		"spring.cloud.config.enabled=false",
		"eureka.client.enabled=false",
		"config.security.oauth.client.id=frontendapp",
		"config.security.oauth.client.secret=12345",
		"oauth.jwt.key=test-signing-key-with-at-least-32-bytes"
})
class OauthApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void passwordGrantIssuesLegacyJwtAndRefreshToken() throws Exception {
		MvcResult result = mockMvc.perform(post("/oauth/token")
						.with(httpBasic("frontendapp", "12345"))
						.param("grant_type", "password")
						.param("username", "admin")
						.param("password", "abc")
						.param("scope", "read"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token_type").value("Bearer"))
				.andExpect(jsonPath("$.refresh_token").isString())
				.andReturn();

		String responseBody = result.getResponse().getContentAsString();
		String accessToken = com.jayway.jsonpath.JsonPath.read(responseBody, "$.access_token");
		String refreshToken = com.jayway.jsonpath.JsonPath.read(responseBody, "$.refresh_token");
		var claims = SignedJWT.parse(accessToken).getJWTClaimsSet();
		assertThat(claims.getStringClaim("nombre")).isEqualTo("admin");
		assertThat(claims.getStringClaim("apellido")).isEqualTo("admin");
		assertThat(claims.getStringClaim("correo")).isEqualTo("admin@gmail.com");

		mockMvc.perform(post("/oauth/token")
						.with(httpBasic("frontendapp", "12345"))
						.param("grant_type", "refresh_token")
						.param("refresh_token", refreshToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.access_token").isString());
	}
}

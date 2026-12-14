package com.pe.oauth.security;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationGrantAuthenticationToken;

public class PasswordGrantAuthenticationToken extends OAuth2AuthorizationGrantAuthenticationToken {

	public static final AuthorizationGrantType PASSWORD_GRANT_TYPE = new AuthorizationGrantType("password");
	public static final String USERNAME_PARAMETER = "username";
	public static final String PASSWORD_PARAMETER = "password";

	public PasswordGrantAuthenticationToken(
			Authentication clientPrincipal,
			String username,
			String password,
			String scope) {
		super(PASSWORD_GRANT_TYPE, clientPrincipal,
				Map.of(
						USERNAME_PARAMETER, username,
						PASSWORD_PARAMETER, password,
						OAuth2ParameterNames.SCOPE, scope));
	}

	public String getUsername() {
		return (String) getAdditionalParameters().get(USERNAME_PARAMETER);
	}

	public String getPassword() {
		return (String) getAdditionalParameters().get(PASSWORD_PARAMETER);
	}

	public String getScope() {
		return (String) getAdditionalParameters().get(OAuth2ParameterNames.SCOPE);
	}
}

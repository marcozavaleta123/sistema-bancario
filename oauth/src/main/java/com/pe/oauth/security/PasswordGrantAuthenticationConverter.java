package com.pe.oauth.security;

import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.util.StringUtils;

public class PasswordGrantAuthenticationConverter implements AuthenticationConverter {

	@Override
	public Authentication convert(HttpServletRequest request) {
		if (!PasswordGrantAuthenticationToken.PASSWORD_GRANT_TYPE.getValue()
				.equals(request.getParameter(OAuth2ParameterNames.GRANT_TYPE))) {
			return null;
		}

		String username = request.getParameter(PasswordGrantAuthenticationToken.USERNAME_PARAMETER);
		String password = request.getParameter(PasswordGrantAuthenticationToken.PASSWORD_PARAMETER);
		if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
			throw invalidRequest("The username and password parameters are required.");
		}

		Authentication clientPrincipal = SecurityContextHolder.getContext().getAuthentication();
		String scope = request.getParameter(OAuth2ParameterNames.SCOPE);
		return new PasswordGrantAuthenticationToken(clientPrincipal, username, password,
				StringUtils.hasText(scope) ? scope : "");
	}

	private OAuth2AuthenticationException invalidRequest(String description) {
		return new OAuth2AuthenticationException(
				new OAuth2Error(OAuth2ErrorCodes.INVALID_REQUEST, description, null));
	}
}

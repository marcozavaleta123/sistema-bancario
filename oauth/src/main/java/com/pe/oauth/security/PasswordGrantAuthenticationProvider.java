package com.pe.oauth.security;

import java.security.Principal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.context.AuthorizationServerContextHolder;
import org.springframework.security.oauth2.server.authorization.token.DefaultOAuth2TokenContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.util.StringUtils;

public class PasswordGrantAuthenticationProvider implements AuthenticationProvider {

	private final AuthenticationManager authenticationManager;
	private final OAuth2AuthorizationService authorizationService;
	private final OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator;

	public PasswordGrantAuthenticationProvider(
			AuthenticationManager authenticationManager,
			OAuth2AuthorizationService authorizationService,
			OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator) {
		this.authenticationManager = authenticationManager;
		this.authorizationService = authorizationService;
		this.tokenGenerator = tokenGenerator;
	}

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		PasswordGrantAuthenticationToken passwordGrantAuthentication =
				(PasswordGrantAuthenticationToken) authentication;
		OAuth2ClientAuthenticationToken clientPrincipal = requireAuthenticatedClient(
				SecurityContextHolder.getContext().getAuthentication());
		RegisteredClient registeredClient = clientPrincipal.getRegisteredClient();
		if (!registeredClient.getAuthorizationGrantTypes()
				.contains(PasswordGrantAuthenticationToken.PASSWORD_GRANT_TYPE)) {
			throw oauth2Exception(OAuth2ErrorCodes.UNAUTHORIZED_CLIENT,
					"The client is not authorized to use the password grant.");
		}

		Authentication userPrincipal = authenticationManager.authenticate(
				UsernamePasswordAuthenticationToken.unauthenticated(
						passwordGrantAuthentication.getUsername(),
						passwordGrantAuthentication.getPassword()));

		Set<String> authorizedScopes = resolveAuthorizedScopes(passwordGrantAuthentication, registeredClient);
		OAuth2Authorization.Builder authorizationBuilder = OAuth2Authorization
				.withRegisteredClient(registeredClient)
				.principalName(userPrincipal.getName())
				.authorizationGrantType(PasswordGrantAuthenticationToken.PASSWORD_GRANT_TYPE)
				.authorizedScopes(authorizedScopes)
				.attribute(Principal.class.getName(), userPrincipal);

		DefaultOAuth2TokenContext.Builder tokenContextBuilder = DefaultOAuth2TokenContext.builder()
				.registeredClient(registeredClient)
				.principal(userPrincipal)
				.authorizationServerContext(AuthorizationServerContextHolder.getContext())
				.authorizedScopes(authorizedScopes)
				.authorizationGrantType(PasswordGrantAuthenticationToken.PASSWORD_GRANT_TYPE)
				.authorizationGrant(passwordGrantAuthentication);

		OAuth2Token generatedAccessToken = tokenGenerator.generate(
				tokenContextBuilder.tokenType(OAuth2TokenType.ACCESS_TOKEN).build());
		if (generatedAccessToken == null) {
			throw oauth2Exception(OAuth2ErrorCodes.SERVER_ERROR, "The access token could not be generated.");
		}

		OAuth2AccessToken accessToken = new OAuth2AccessToken(
				OAuth2AccessToken.TokenType.BEARER,
				generatedAccessToken.getTokenValue(),
				generatedAccessToken.getIssuedAt(),
				generatedAccessToken.getExpiresAt(),
				authorizedScopes);
		authorizationBuilder.token(accessToken, metadata -> {
			if (generatedAccessToken instanceof Jwt jwt) {
				metadata.put(OAuth2Authorization.Token.CLAIMS_METADATA_NAME, jwt.getClaims());
			}
		});

		OAuth2RefreshToken refreshToken = generateRefreshToken(
				tokenContextBuilder, registeredClient, authorizationBuilder);
		authorizationService.save(authorizationBuilder.build());

		return new OAuth2AccessTokenAuthenticationToken(
				registeredClient, clientPrincipal, accessToken, refreshToken);
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return PasswordGrantAuthenticationToken.class.isAssignableFrom(authentication);
	}

	private OAuth2ClientAuthenticationToken requireAuthenticatedClient(Authentication clientPrincipal) {
		if (clientPrincipal instanceof OAuth2ClientAuthenticationToken clientAuthentication
				&& clientAuthentication.isAuthenticated()) {
			return clientAuthentication;
		}
		throw oauth2Exception(OAuth2ErrorCodes.INVALID_CLIENT, "Client authentication is required.");
	}

	private Set<String> resolveAuthorizedScopes(
			PasswordGrantAuthenticationToken passwordGrantAuthentication,
			RegisteredClient registeredClient) {
		String scope = passwordGrantAuthentication.getScope();
		Set<String> requestedScopes = StringUtils.hasText(scope)
				? Arrays.stream(scope.split("\\s+")).collect(Collectors.toSet())
				: new HashSet<>(registeredClient.getScopes());
		if (!registeredClient.getScopes().containsAll(requestedScopes)) {
			throw oauth2Exception(OAuth2ErrorCodes.INVALID_SCOPE, "The requested scope is not allowed.");
		}
		return requestedScopes;
	}

	private OAuth2RefreshToken generateRefreshToken(
			DefaultOAuth2TokenContext.Builder tokenContextBuilder,
			RegisteredClient registeredClient,
			OAuth2Authorization.Builder authorizationBuilder) {
		if (!registeredClient.getAuthorizationGrantTypes().contains(AuthorizationGrantType.REFRESH_TOKEN)) {
			return null;
		}
		OAuth2Token generatedRefreshToken = tokenGenerator.generate(
				tokenContextBuilder.tokenType(OAuth2TokenType.REFRESH_TOKEN).build());
		if (!(generatedRefreshToken instanceof OAuth2RefreshToken refreshToken)) {
			throw oauth2Exception(OAuth2ErrorCodes.SERVER_ERROR, "The refresh token could not be generated.");
		}
		authorizationBuilder.refreshToken(refreshToken);
		return refreshToken;
	}

	private OAuth2AuthenticationException oauth2Exception(String errorCode, String description) {
		return new OAuth2AuthenticationException(new OAuth2Error(errorCode, description, null));
	}
}

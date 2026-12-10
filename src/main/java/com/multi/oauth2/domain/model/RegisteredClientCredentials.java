package com.multi.oauth2.domain.model;

/**
 * Cliente recém-cadastrado com o segredo em texto claro, devolvido
 * <strong>uma única vez</strong> no cadastro — depois disso só o hash
 * BCrypt fica guardado. O {@code toString} não inclui o segredo para ele
 * nunca vazar em log.
 */
public final class RegisteredClientCredentials {

	private final RegisteredOAuthClient client;
	private final String clientSecret;

	public RegisteredClientCredentials(RegisteredOAuthClient client, String clientSecret) {
		this.client = client;
		this.clientSecret = clientSecret;
	}

	public RegisteredOAuthClient client() {
		return client;
	}

	public String clientSecret() {
		return clientSecret;
	}

	@Override
	public String toString() {
		return "RegisteredClientCredentials[clientId=" + client.clientId() + ", clientSecret=<redacted>]";
	}
}

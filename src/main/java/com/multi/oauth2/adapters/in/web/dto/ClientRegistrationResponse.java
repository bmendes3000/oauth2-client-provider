package com.multi.oauth2.adapters.in.web.dto;

import java.time.Instant;
import java.util.Set;

/**
 * Resposta do cadastro. O {@code clientSecret} aparece
 * <strong>uma única vez</strong>, aqui — depois disso ele não pode mais
 * ser recuperado (só o hash BCrypt fica guardado).
 */
public record ClientRegistrationResponse(
		String clientId,
		String clientSecret,
		String clientName,
		String description,
		String clientUrl,
		String clientType,
		String redirectUri,
		Set<String> scopes,
		Instant registeredAt) {
}

package com.multi.oauth2.domain.model;

import java.time.Instant;
import java.util.Set;

/**
 * Visão de domínio de um cliente OAuth2 (o antigo {@code ClientVO}).
 * O segredo nunca aparece aqui: ele só é devolvido uma vez, no cadastro
 * (ver {@link RegisteredClientCredentials}).
 */
public record RegisteredOAuthClient(
		String id,
		String clientId,
		String clientName,
		String description,
		String clientUrl,
		String clientType,
		String ownerUserid,
		String redirectUri,
		Set<String> scopes,
		Instant registeredAt) {
}

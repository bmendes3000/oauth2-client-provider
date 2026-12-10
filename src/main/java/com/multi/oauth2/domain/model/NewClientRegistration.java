package com.multi.oauth2.domain.model;

import java.util.Set;

/** Dados para cadastrar um cliente (o antigo {@code insertclient.do}). */
public record NewClientRegistration(
		String clientName,
		String description,
		String clientUrl,
		String clientType,
		String ownerUserid,
		String redirectUri,
		Set<String> scopes) {
}

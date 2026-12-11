package com.multi.oauth2.adapters.in.web.dto;

import java.time.Instant;
import java.util.Set;

/** Cliente listado ou consultado — sem o segredo. */
public record ClientSummaryResponse(
		String clientId,
		String clientName,
		String description,
		String clientUrl,
		String clientType,
		String redirectUri,
		Set<String> scopes,
		Instant registeredAt) {
}

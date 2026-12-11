package com.multi.oauth2.adapters.in.web.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

/** Corpo do cadastro de cliente (o antigo formulário de {@code insertclient.do}). */
public record ClientRegistrationRequest(
		@NotBlank String clientName,
		String description,
		String clientUrl,
		String clientType,
		@NotBlank String redirectUri,
		@NotEmpty Set<@NotBlank String> scopes) {
}

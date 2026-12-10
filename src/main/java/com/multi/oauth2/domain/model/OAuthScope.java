package com.multi.oauth2.domain.model;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import com.multi.oauth2.domain.exception.InvalidScopeException;

/**
 * Scopes do provedor original ({@code OAuth2Scope}, 2014), com as descrições
 * em pt-BR que já estavam no código. No original os scopes eram separados
 * por vírgula; no OAuth 2.1 eles são separados por espaço.
 */
public enum OAuthScope {

	PERSONALINFO("personalinfo", "Informações Pessoais."),
	READEMAIL("reademail", "Ler Email."),
	SENDEMAIL("sendemail", "Enviar Email."),
	WRITEBOARD("writeboard", "Escrita Mural."),
	READBOARD("readboard", "Leitura Mural."),
	CALENDAR("calendar", "Calendário.");

	private final String scope;
	private final String description;

	OAuthScope(String scope, String description) {
		this.scope = scope;
		this.description = description;
	}

	public String scope() {
		return scope;
	}

	public String description() {
		return description;
	}

	/** Todos os scopes do domínio, sem o {@code openid} do OpenID Connect. */
	public static Set<String> allNames() {
		return Arrays.stream(values()).map(OAuthScope::scope).collect(Collectors.toSet());
	}

	public static OAuthScope fromName(String scope) {
		return Arrays.stream(values())
				.filter(candidate -> candidate.scope.equals(scope))
				.findFirst()
				.orElseThrow(() -> new InvalidScopeException(scope));
	}

	public static boolean isKnown(String scope) {
		return Arrays.stream(values()).anyMatch(candidate -> candidate.scope.equals(scope));
	}

	/** Descrição para a página de consentimento; {@code openid} não é um scope do domínio. */
	public static String descriptionOf(String scope) {
		if ("openid".equals(scope)) {
			return "Identificação do usuário (OpenID Connect).";
		}
		return Arrays.stream(values())
				.filter(candidate -> candidate.scope.equals(scope))
				.findFirst()
				.map(OAuthScope::description)
				.orElse(scope);
	}
}

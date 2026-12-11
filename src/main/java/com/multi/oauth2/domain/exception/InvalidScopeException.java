package com.multi.oauth2.domain.exception;

/** Scope pedido não existe no provedor (o antigo {@code INVALID_SCOPE}). */
public class InvalidScopeException extends RuntimeException {

	public InvalidScopeException(String scope) {
		super("Scope desconhecido: " + scope);
	}
}

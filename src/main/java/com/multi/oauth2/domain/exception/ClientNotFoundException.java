package com.multi.oauth2.domain.exception;

/** Cliente não encontrado no repositório de clientes registrados. */
public class ClientNotFoundException extends RuntimeException {

	public ClientNotFoundException(String clientId) {
		super("Cliente não encontrado: " + clientId);
	}
}

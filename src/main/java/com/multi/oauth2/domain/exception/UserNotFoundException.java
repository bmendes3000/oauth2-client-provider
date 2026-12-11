package com.multi.oauth2.domain.exception;

/** Usuário não encontrado no repositório de usuários. */
public class UserNotFoundException extends RuntimeException {

	public UserNotFoundException(String userid) {
		super("Usuário não encontrado: " + userid);
	}
}

package com.multi.oauth2.adapters.in.web;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.multi.oauth2.domain.exception.ClientNotFoundException;
import com.multi.oauth2.domain.exception.InvalidScopeException;
import com.multi.oauth2.domain.exception.UserNotFoundException;

/** Erros de domínio da API viram respostas JSON com o status certo. */
@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(ClientNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public Map<String, String> handleNotFound(ClientNotFoundException e) {
		return Map.of("error", "not_found", "message", e.getMessage());
	}

	@ExceptionHandler(UserNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public Map<String, String> handleUserNotFound(UserNotFoundException e) {
		return Map.of("error", "not_found", "message", e.getMessage());
	}

	@ExceptionHandler({InvalidScopeException.class, IllegalArgumentException.class})
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Map<String, String> handleBadRequest(RuntimeException e) {
		return Map.of("error", "invalid_request", "message", e.getMessage());
	}
}

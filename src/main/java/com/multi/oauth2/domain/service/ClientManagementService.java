package com.multi.oauth2.domain.service;

import java.net.URI;
import java.util.List;

import org.springframework.stereotype.Service;

import com.multi.oauth2.domain.exception.ClientNotFoundException;
import com.multi.oauth2.domain.model.NewClientRegistration;
import com.multi.oauth2.domain.model.OAuthScope;
import com.multi.oauth2.domain.model.RegisteredClientCredentials;
import com.multi.oauth2.domain.model.RegisteredOAuthClient;
import com.multi.oauth2.domain.ports.in.ClientManagementUseCase;
import com.multi.oauth2.domain.ports.out.ClientRepositoryPort;

/** Regras de cadastro de clientes: nome e redirect_uri obrigatórios, scopes conhecidos. */
@Service
public class ClientManagementService implements ClientManagementUseCase {

	private final ClientRepositoryPort clients;

	public ClientManagementService(ClientRepositoryPort clients) {
		this.clients = clients;
	}

	@Override
	public RegisteredClientCredentials register(NewClientRegistration registration) {
		validate(registration);
		return clients.save(registration);
	}

	@Override
	public List<RegisteredOAuthClient> list() {
		return clients.findAll();
	}

	@Override
	public RegisteredOAuthClient findByClientId(String clientId) {
		return clients.findByClientId(clientId).orElseThrow(() -> new ClientNotFoundException(clientId));
	}

	@Override
	public void deleteByClientId(String clientId) {
		findByClientId(clientId);
		clients.deleteByClientId(clientId);
	}

	private void validate(NewClientRegistration registration) {
		if (registration.clientName() == null || registration.clientName().isBlank()) {
			throw new IllegalArgumentException("clientName é obrigatório");
		}
		if (registration.redirectUri() == null || registration.redirectUri().isBlank()) {
			throw new IllegalArgumentException("redirectUri é obrigatório");
		}
		URI redirectUri;
		try {
			redirectUri = URI.create(registration.redirectUri());
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("redirectUri inválida: " + registration.redirectUri());
		}
		if (!"http".equalsIgnoreCase(redirectUri.getScheme()) && !"https".equalsIgnoreCase(redirectUri.getScheme())) {
			throw new IllegalArgumentException("redirectUri deve ser http(s): " + registration.redirectUri());
		}
		if (registration.scopes() == null || registration.scopes().isEmpty()) {
			throw new IllegalArgumentException("ao menos um scope é obrigatório");
		}
		for (String scope : registration.scopes()) {
			// Lança InvalidScopeException para scope desconhecido.
			OAuthScope.fromName(scope);
		}
	}
}

package com.multi.oauth2.adapters.in.web.mapper;

import org.springframework.stereotype.Component;

import com.multi.oauth2.adapters.in.web.dto.ClientRegistrationRequest;
import com.multi.oauth2.adapters.in.web.dto.ClientRegistrationResponse;
import com.multi.oauth2.adapters.in.web.dto.ClientSummaryResponse;
import com.multi.oauth2.domain.model.NewClientRegistration;
import com.multi.oauth2.domain.model.RegisteredClientCredentials;
import com.multi.oauth2.domain.model.RegisteredOAuthClient;

@Component
public class ClientWebMapper {

	public NewClientRegistration toDomain(ClientRegistrationRequest request, String ownerUserid) {
		return new NewClientRegistration(
				request.clientName(),
				request.description(),
				request.clientUrl(),
				request.clientType(),
				ownerUserid,
				request.redirectUri(),
				request.scopes());
	}

	public ClientRegistrationResponse toRegistrationResponse(RegisteredClientCredentials credentials) {
		RegisteredOAuthClient client = credentials.client();
		return new ClientRegistrationResponse(
				client.clientId(),
				credentials.clientSecret(),
				client.clientName(),
				client.description(),
				client.clientUrl(),
				client.clientType(),
				client.redirectUri(),
				client.scopes(),
				client.registeredAt());
	}

	public ClientSummaryResponse toSummary(RegisteredOAuthClient client) {
		return new ClientSummaryResponse(
				client.clientId(),
				client.clientName(),
				client.description(),
				client.clientUrl(),
				client.clientType(),
				client.redirectUri(),
				client.scopes(),
				client.registeredAt());
	}
}

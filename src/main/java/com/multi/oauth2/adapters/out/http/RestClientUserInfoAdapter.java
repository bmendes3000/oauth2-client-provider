package com.multi.oauth2.adapters.out.http;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.multi.oauth2.domain.model.DemoUser;
import com.multi.oauth2.domain.ports.out.UserInfoClientPort;

/**
 * Chama o recurso protegido {@code /resource/myinfo} com o access token do
 * cliente de demonstração (o antigo {@code myinfo.jsp}, que fazia GET com
 * {@code commons-httpclient}). O {@code OAuth2AuthorizedClientManager}
 * renova o token com o refresh token quando ele expira.
 */
@Component
public class RestClientUserInfoAdapter implements UserInfoClientPort {

	private final OAuth2AuthorizedClientManager authorizedClientManager;
	private final String resourceUrl;
	private final RestClient restClient = RestClient.create();

	public RestClientUserInfoAdapter(OAuth2AuthorizedClientManager authorizedClientManager,
			@Value("${app.issuer}") String issuer) {
		this.authorizedClientManager = authorizedClientManager;
		this.resourceUrl = issuer + "/resource/myinfo";
	}

	@Override
	public DemoUser fetchMyInfo() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()) {
			throw new IllegalStateException("Usuário não autenticado");
		}
		OAuth2AuthorizedClient authorizedClient = authorizedClientManager.authorize(
				OAuth2AuthorizeRequest.withClientRegistrationId("demo-client")
						.principal(authentication)
						.build());
		if (authorizedClient == null || authorizedClient.getAccessToken() == null) {
			throw new IllegalStateException(
					"Cliente OAuth2 não autorizado — inicie o fluxo em /oauth2/authorization/demo-client");
		}
		return restClient.get()
				.uri(resourceUrl)
				.headers(headers -> headers.setBearerAuth(authorizedClient.getAccessToken().getTokenValue()))
				.retrieve()
				.body(DemoUser.class);
	}
}

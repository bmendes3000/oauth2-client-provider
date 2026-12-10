package com.multi.oauth2.infrastructure.config;

import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;

import com.multi.oauth2.domain.model.OAuthScope;

/**
 * Registra o cliente de demonstração (o antigo {@code oauth2client}, que
 * tinha client_id e client_secret fixos no código) na primeira execução.
 * O segredo vem de variável de ambiente e é guardado com BCrypt.
 */
@Component
public class ClientSeeder implements ApplicationRunner {

	private final RegisteredClientRepository registeredClients;
	private final PasswordEncoder passwordEncoder;
	private final String clientId;
	private final String clientSecret;
	private final String redirectUri;

	public ClientSeeder(RegisteredClientRepository registeredClients, PasswordEncoder passwordEncoder,
			@Value("${app.demo.client-id}") String clientId,
			@Value("${app.demo.client-secret}") String clientSecret,
			@Value("${app.demo.redirect-uri}") String redirectUri) {
		this.registeredClients = registeredClients;
		this.passwordEncoder = passwordEncoder;
		this.clientId = clientId;
		this.clientSecret = clientSecret;
		this.redirectUri = redirectUri;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (registeredClients.findByClientId(clientId) != null) {
			return;
		}
		Set<String> scopes = new LinkedHashSet<>();
		scopes.add("openid");
		scopes.addAll(OAuthScope.allNames());
		RegisteredClient demoClient = RegisteredClient.withId(UUID.randomUUID().toString())
				.clientId(clientId)
				.clientSecret(passwordEncoder.encode(clientSecret))
				.clientName("Demo Client")
				.clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
				.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
				.authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
				.redirectUri(redirectUri)
				.scopes(granted -> granted.addAll(scopes))
				.clientSettings(ClientSettings.builder()
						// O original não tinha PKCE; o cliente é confidencial e se
						// autentica com client_secret_basic.
						.requireProofKey(false)
						// O original tinha a tela de consentimento (auth.jsp).
						.requireAuthorizationConsent(true)
						.build())
				.tokenSettings(TokenSettings.builder()
						// O original expirava o access token em 3600 segundos.
						.accessTokenTimeToLive(Duration.ofHours(1))
						.refreshTokenTimeToLive(Duration.ofDays(7))
						.reuseRefreshTokens(true)
						.authorizationCodeTimeToLive(Duration.ofMinutes(5))
						.build())
				.build();
		registeredClients.save(demoClient);
	}
}

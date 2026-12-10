package com.multi.oauth2.adapters.out.persistence;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;

import com.multi.oauth2.domain.exception.ClientNotFoundException;
import com.multi.oauth2.domain.model.NewClientRegistration;
import com.multi.oauth2.domain.model.RegisteredClientCredentials;
import com.multi.oauth2.domain.model.RegisteredOAuthClient;
import com.multi.oauth2.domain.ports.out.ClientRepositoryPort;

/**
 * Clientes OAuth2 persistidos no {@code RegisteredClientRepository} do
 * Authorization Server (tabela {@code oauth2_registered_client}).
 *
 * <p>O {@code RegisteredClient} não tem os campos {@code description},
 * {@code clientUrl}, {@code clientType} e {@code ownerUserid} do antigo
 * {@code ClientVO}; eles viajam nas configurações do cliente
 * ({@code ClientSettings}, chaves {@code app.*}), que o repositório JDBC
 * serializa em JSON e devolve intactas na leitura.
 *
 * <p>O repositório do framework não tem listagem nem remoção, por isso a
 * listagem consulta os ids na tabela e a remoção apaga também as
 * autorizações e os consentimentos daquele cliente.
 */
@Component
public class RegisteredClientRepositoryAdapter implements ClientRepositoryPort {

	private static final String SETTING_DESCRIPTION = "app.description";
	private static final String SETTING_CLIENT_URL = "app.client-url";
	private static final String SETTING_CLIENT_TYPE = "app.client-type";
	private static final String SETTING_OWNER_USERID = "app.owner-userid";

	private final RegisteredClientRepository registeredClients;
	private final JdbcOperations jdbc;
	private final PasswordEncoder passwordEncoder;
	private final SecureRandom secureRandom = new SecureRandom();

	public RegisteredClientRepositoryAdapter(RegisteredClientRepository registeredClients,
			JdbcOperations jdbc, PasswordEncoder passwordEncoder) {
		this.registeredClients = registeredClients;
		this.jdbc = jdbc;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public RegisteredClientCredentials save(NewClientRegistration registration) {
		String clientId = UUID.randomUUID().toString();
		String rawSecret = generateSecret();
		RegisteredClient client = RegisteredClient.withId(UUID.randomUUID().toString())
				.clientId(clientId)
				.clientSecret(passwordEncoder.encode(rawSecret))
				.clientName(registration.clientName())
				.clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
				.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
				.authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
				.redirectUri(registration.redirectUri())
				.scopes(scopes -> scopes.addAll(registration.scopes()))
				.clientSettings(ClientSettings.builder()
						// O original não tinha PKCE; o cliente de demonstração é
						// confidencial e se autentica com client_secret_basic.
						.requireProofKey(false)
						// O original tinha a tela de consentimento (auth.jsp).
						.requireAuthorizationConsent(true)
						.setting(SETTING_DESCRIPTION, nullToEmpty(registration.description()))
						.setting(SETTING_CLIENT_URL, nullToEmpty(registration.clientUrl()))
						.setting(SETTING_CLIENT_TYPE, nullToEmpty(registration.clientType()))
						.setting(SETTING_OWNER_USERID, nullToEmpty(registration.ownerUserid()))
						.build())
				.tokenSettings(TokenSettings.builder()
						// O original expirava o access token em 3600 segundos.
						.accessTokenTimeToLive(Duration.ofHours(1))
						.refreshTokenTimeToLive(Duration.ofDays(7))
						.reuseRefreshTokens(true)
						.authorizationCodeTimeToLive(Duration.ofMinutes(5))
						.build())
				.build();
		registeredClients.save(client);
		return new RegisteredClientCredentials(toDomain(client), rawSecret);
	}

	@Override
	public Optional<RegisteredOAuthClient> findByClientId(String clientId) {
		return Optional.ofNullable(registeredClients.findByClientId(clientId)).map(this::toDomain);
	}

	@Override
	public List<RegisteredOAuthClient> findAll() {
		List<String> clientIds = jdbc.queryForList(
				"SELECT client_id FROM oauth2_registered_client ORDER BY client_id", String.class);
		List<RegisteredOAuthClient> result = new ArrayList<>();
		for (String clientId : clientIds) {
			findByClientId(clientId).ifPresent(result::add);
		}
		return result;
	}

	@Override
	public void deleteByClientId(String clientId) {
		RegisteredClient client = registeredClients.findByClientId(clientId);
		if (client == null) {
			throw new ClientNotFoundException(clientId);
		}
		String id = client.getId();
		jdbc.update("DELETE FROM oauth2_authorization_consent WHERE registered_client_id = ?", id);
		jdbc.update("DELETE FROM oauth2_authorization WHERE registered_client_id = ?", id);
		jdbc.update("DELETE FROM oauth2_registered_client WHERE id = ?", id);
	}

	private RegisteredOAuthClient toDomain(RegisteredClient client) {
		ClientSettings settings = client.getClientSettings();
		return new RegisteredOAuthClient(
				client.getId(),
				client.getClientId(),
				client.getClientName(),
				stringSetting(settings, SETTING_DESCRIPTION),
				stringSetting(settings, SETTING_CLIENT_URL),
				stringSetting(settings, SETTING_CLIENT_TYPE),
				stringSetting(settings, SETTING_OWNER_USERID),
				client.getRedirectUris().stream().findFirst().orElse(""),
				Set.copyOf(client.getScopes()),
				client.getClientIdIssuedAt());
	}

	private String stringSetting(ClientSettings settings, String key) {
		Object value = settings.getSetting(key);
		return value == null ? "" : value.toString();
	}

	private String nullToEmpty(String value) {
		return value == null ? "" : value;
	}

	private String generateSecret() {
		byte[] bytes = new byte[32];
		secureRandom.nextBytes(bytes);
		return HexFormat.of().formatHex(bytes);
	}
}

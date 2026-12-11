package com.multi.oauth2.adapters.in.web;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.util.UriComponentsBuilder;

import com.jayway.jsonpath.JsonPath;

/**
 * Fluxo completo do authorization_code (o antigo fluxo do
 * {@code OAuth2Controller}: {@code GET /oauth2/auth} → consentimento →
 * código → {@code /oauth2/token} → recurso com Bearer token), mais os
 * casos de erro. Roda com MockMvc e H2 em memória, sem serviço externo.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthorizationFlowTest {

	private static final String CLIENT_ID = "demo-client";
	private static final String CLIENT_SECRET = "test-demo-secret";
	private static final String REDIRECT_URI = "http://localhost:8080/login/oauth2/code/demo-client";
	private static final String USERNAME = "demo";
	private static final String PASSWORD = "test-demo-password";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JwtDecoder jwtDecoder;

	@Test
	void authorizationCodeFlowIssuesTokenAndResourceAcceptsIt() throws Exception {
		MockHttpSession session = login();
		Tokens tokens = authorizationCodeFlow(session, "openid personalinfo");

		assertThat(tokens.accessToken()).isNotBlank();
		assertThat(tokens.refreshToken()).isNotBlank();

		Jwt jwt = jwtDecoder.decode(tokens.accessToken());
		assertThat(jwt.getSubject()).isEqualTo(USERNAME);
		assertThat(jwt.getClaimAsStringList("scope")).contains("personalinfo");

		mvc.perform(get("/resource/myinfo")
						.header("Authorization", "Bearer " + tokens.accessToken()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.userid").value(USERNAME));
	}

	@Test
	void refreshTokenFlowIssuesNewAccessToken() throws Exception {
		Tokens tokens = authorizationCodeFlow(login(), "openid personalinfo");

		MvcResult result = mvc.perform(post("/oauth2/token")
						.with(httpBasic(CLIENT_ID, CLIENT_SECRET))
						.param("grant_type", "refresh_token")
						.param("refresh_token", tokens.refreshToken()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.access_token").exists())
				.andReturn();
		String newAccessToken = JsonPath.read(result.getResponse().getContentAsString(), "$.access_token");
		assertThat(newAccessToken).isNotEqualTo(tokens.accessToken());
	}

	@Test
	void resourceEndpointWithoutTokenReturns401() throws Exception {
		mvc.perform(get("/resource/myinfo")).andExpect(status().isUnauthorized());
	}

	@Test
	void resourceEndpointWithTokenWithoutScopeReturns403() throws Exception {
		Tokens tokens = authorizationCodeFlow(login(), "openid");

		mvc.perform(get("/resource/myinfo")
						.header("Authorization", "Bearer " + tokens.accessToken()))
				.andExpect(status().isForbidden());
	}

	@Test
	void tokenEndpointRejectsClientCredentialsGrant() throws Exception {
		// O original já recusava password e client_credentials; o servidor
		// atual nem oferece esses grants. Como o demo-client não está
		// registrado para client_credentials, o erro é unauthorized_client
		// (o cliente não está autorizado para esse grant), e não
		// unsupported_grant_type.
		mvc.perform(post("/oauth2/token")
						.with(httpBasic(CLIENT_ID, CLIENT_SECRET))
						.param("grant_type", "client_credentials"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("unauthorized_client"));
	}

	@Test
	void tokenEndpointRejectsWrongSecret() throws Exception {
		mvc.perform(post("/oauth2/token")
						.with(httpBasic(CLIENT_ID, "senha-errada"))
						.param("grant_type", "client_credentials"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.error").value("invalid_client"));
	}

	private MockHttpSession login() throws Exception {
		MvcResult result = mvc.perform(formLogin().user(USERNAME).password(PASSWORD)).andReturn();
		return (MockHttpSession) result.getRequest().getSession(false);
	}

	/**
	 * Troca o código por tokens. Se o consentimento ainda não foi dado,
	 * passa pela página de consentimento; se já foi (outro teste aprovou
	 * esses scopes), o servidor devolve o código direto.
	 */
	private Tokens authorizationCodeFlow(MockHttpSession session, String scope) throws Exception {
		MvcResult authorize = mvc.perform(get("/oauth2/authorize")
						.session(session)
						.queryParam("response_type", "code")
						.queryParam("client_id", CLIENT_ID)
						.queryParam("redirect_uri", REDIRECT_URI)
						.queryParam("scope", scope)
						.queryParam("state", "test-state"))
				.andExpect(status().is3xxRedirection())
				.andReturn();
		String location = authorize.getResponse().getRedirectedUrl();
		if (location != null && location.contains("/oauth2/consent")) {
			mvc.perform(get(URI.create(location)).session(session)).andExpect(status().isOk());
			// O state da página de consentimento NÃO é o state original da
			// requisição: o servidor gera um state novo e guarda a
			// autorização "em voo" sob ele. O POST de consentimento tem que
			// devolver esse state gerado, senão o servidor não encontra a
			// autorização e responde 400 (invalid_request). Atenção: o
			// getQueryParams() do UriComponentsBuilder NÃO decodifica os
			// valores (%3D continua %3D) — sem decodificar, o POST codifica
			// o % de novo (%253D) e o state não casa.
			String consentState = queryParam(location, "state");
			MvcResult consent = mvc.perform(post("/oauth2/authorize")
							.session(session)
							.with(csrf())
							.param("client_id", CLIENT_ID)
							.param("state", consentState)
							.param("scope", scope.split(" ")))
					.andExpect(status().is3xxRedirection())
					.andReturn();
			location = consent.getResponse().getRedirectedUrl();
		}
		String code = queryParam(location, "code");
		assertThat(code).isNotNull();

		MvcResult token = mvc.perform(post("/oauth2/token")
						.with(httpBasic(CLIENT_ID, CLIENT_SECRET))
						.param("grant_type", "authorization_code")
						.param("code", code)
						.param("redirect_uri", REDIRECT_URI))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token_type").value("Bearer"))
				.andExpect(jsonPath("$.access_token").exists())
				.andExpect(jsonPath("$.refresh_token").exists())
				// O expires_in é 3600 no instante da emissão, mas 1s pode
				// passar entre a emissão e a leitura da resposta.
				.andExpect(jsonPath("$.expires_in").value(greaterThanOrEqualTo(3590)))
				.andReturn();
		String body = token.getResponse().getContentAsString();
		return new Tokens(JsonPath.read(body, "$.access_token"), JsonPath.read(body, "$.refresh_token"));
	}

	private record Tokens(String accessToken, String refreshToken) {
	}

	/**
	 * Lê um parâmetro da query da URL e o decodifica. O
	 * {@code UriComponentsBuilder.getQueryParams()} devolve os valores ainda
	 * codificados (%3D continua %3D); sem decodificar aqui, o valor vai
	 * codificado duas vezes no POST seguinte e o servidor não o reconhece
	 * (o state do consentimento e o authorization code terminam com "=").
	 */
	private static String queryParam(String uri, String name) {
		String value = UriComponentsBuilder.fromUriString(uri)
				.build().getQueryParams().getFirst(name);
		assertThat(value).isNotNull();
		return URLDecoder.decode(value, StandardCharsets.UTF_8);
	}
}

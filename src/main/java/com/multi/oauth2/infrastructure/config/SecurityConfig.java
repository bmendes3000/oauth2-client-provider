package com.multi.oauth2.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

/**
 * Três cadeias de filtros:
 *
 * <ol>
 *   <li>Endpoints do protocolo OAuth2/OIDC ({@code /oauth2/**},
 *       {@code /.well-known/**}, {@code /userinfo}) — cadeia do servidor de
 *       autorização, com página de consentimento própria.</li>
 *   <li>Recurso protegido ({@code /resource/**}) — só JWT (resource
 *       server), sem sessão, 401 sem token e 403 sem o scope.</li>
 *   <li>Todo o resto — login por formulário e login OAuth2 do cliente de
 *       demonstração, com sessão.</li>
 * </ol>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

	/**
	 * Cadeia do servidor de autorização. O {@code OAuth2AuthorizationServerConfigurer}
	 * (padrão da documentação oficial do Spring Authorization Server) já
	 * registra os endpoints do protocolo; aqui só ligamos o OIDC e a página
	 * de consentimento em {@code /oauth2/consent}.
	 */
	@Bean
	@Order(1)
	SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
		// No Security 7, a fábrica estática authorizationServer() não existe
		// mais: o configurador é construído diretamente (pacote
		// org.springframework.security.config.annotation.web.configurers
		// .oauth2.server.authorization).
		OAuth2AuthorizationServerConfigurer authorizationServerConfigurer =
				new OAuth2AuthorizationServerConfigurer();
		http
				.securityMatcher(authorizationServerConfigurer.getEndpointsMatcher())
				.with(authorizationServerConfigurer, authorizationServer -> authorizationServer
						.oidc(Customizer.withDefaults())
						.authorizationEndpoint(authorizationEndpoint ->
								authorizationEndpoint.consentPage("/oauth2/consent")))
				.authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated())
				.exceptionHandling(exceptions -> exceptions.defaultAuthenticationEntryPointFor(
						new LoginUrlAuthenticationEntryPoint("/login"),
						new MediaTypeRequestMatcher(MediaType.TEXT_HTML)));
		return http.build();
	}

	/** Recurso protegido: só Bearer JWT, sem sessão e sem CSRF (API stateless). */
	@Bean
	@Order(2)
	SecurityFilterChain resourceSecurityFilterChain(HttpSecurity http) throws Exception {
		http
				.securityMatcher("/resource/**")
				.authorizeHttpRequests(authorize -> authorize
						.requestMatchers(HttpMethod.GET, "/resource/myinfo").hasAuthority("SCOPE_personalinfo")
						.anyRequest().denyAll())
				.oauth2ResourceServer(resourceServer -> resourceServer.jwt(Customizer.withDefaults()))
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.csrf(AbstractHttpConfigurer::disable);
		return http.build();
	}

	/** Páginas do navegador: login por formulário e login OAuth2 do cliente de demonstração. */
	@Bean
	@Order(3)
	SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
		http
				.authorizeHttpRequests(authorize -> authorize
						.requestMatchers("/", "/error").permitAll()
						.requestMatchers("/oauth2/consent", "/admin/**", "/myinfo").authenticated()
						.anyRequest().authenticated())
				.formLogin(form -> form.loginPage("/login").permitAll())
				.oauth2Login(Customizer.withDefaults());
		return http.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	/**
	 * Decodificador JWT do resource server, construído a partir da mesma
	 * {@code JWKSource} do servidor de autorização — sem chamada HTTP para
	 * buscar o JWKS (o servidor e o recurso rodam na mesma aplicação).
	 * Valida emissor e expiração.
	 */
	@Bean
	JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource,
			@Value("${spring.security.oauth2.authorizationserver.issuer}") String issuer) {
		NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSource(jwkSource).build();
		decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer));
		return decoder;
	}
}

package com.multi.oauth2.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.security.oauth2.server.authorization.InMemoryOAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;

/**
 * Persistência do Authorization Server em JDBC (o antigo iBatis + Oracle,
 * tabelas {@code tbl_client} / {@code tbl_token}).
 *
 * <ul>
 *   <li>Clientes em {@code oauth2_registered_client};</li>
 *   <li>Códigos e tokens emitidos em {@code oauth2_authorization};</li>
 *   <li>Consentimentos em memória (bean explícito abaixo — a
 *       auto-configuração do Boot não registra esse bean quando a cadeia do
 *       servidor é montada manualmente com o configurador).</li>
 * </ul>
 *
 * As tabelas são criadas na inicialização pelos scripts oficiais que vêm no
 * jar (ver {@code spring.sql.init.schema-locations} no
 * {@code application.properties}).
 */
@Configuration
public class AuthorizationServerConfig {

	@Bean
	RegisteredClientRepository registeredClientRepository(JdbcOperations jdbcOperations) {
		return new JdbcRegisteredClientRepository(jdbcOperations);
	}

	@Bean
	OAuth2AuthorizationService authorizationService(JdbcOperations jdbcOperations,
			RegisteredClientRepository registeredClientRepository) {
		return new JdbcOAuth2AuthorizationService(jdbcOperations, registeredClientRepository);
	}

	@Bean
	OAuth2AuthorizationConsentService authorizationConsentService() {
		return new InMemoryOAuth2AuthorizationConsentService();
	}
}

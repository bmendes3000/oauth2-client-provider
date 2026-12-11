package com.multi.oauth2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Servidor de autorização OAuth 2.1 / OpenID Connect + cliente de
 * demonstração + recurso protegido, na mesma aplicação.
 *
 * <p>Reescrita do repositório original (2012-2014), que tinha dois WARs
 * Eclipse — {@code oauth2provider} (Spring 3.1 + iBatis + Oracle, com uma
 * implementação própria de OAuth2) e {@code oauth2client} (JSPs +
 * commons-httpclient 3.1) — agora sobre o Spring Authorization Server
 * (parte do Spring Security 7.2 no Spring Boot 4.2.0), Java 25 e layout
 * hexagonal.
 */
@SpringBootApplication
public class Oauth2ClientProviderApplication {

	public static void main(String[] args) {
		SpringApplication.run(Oauth2ClientProviderApplication.class, args);
	}
}

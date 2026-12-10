package com.multi.oauth2.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

/**
 * Usuário de demonstração (o antigo seed tinha {@code teste1}, {@code teste2}
 * e {@code t1000} com a senha {@code 1234} em texto claro no SQL — removido).
 * A senha vem de variável de ambiente e é guardada com BCrypt.
 */
@Configuration
public class DemoUserConfig {

	@Bean
	UserDetailsService userDetailsService(PasswordEncoder passwordEncoder,
			@Value("${app.demo.username}") String username,
			@Value("${app.demo.password}") String password) {
		return new InMemoryUserDetailsManager(
				User.withUsername(username)
						.password(passwordEncoder.encode(password))
						.roles("USER")
						.build());
	}
}

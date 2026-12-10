package com.multi.oauth2.adapters.out.users;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import com.multi.oauth2.domain.model.DemoUser;
import com.multi.oauth2.domain.ports.out.UserRepositoryPort;

/** Usuários lidos do mesmo {@code UserDetailsService} usado pelo login. */
@Component
public class InMemoryUserRepositoryAdapter implements UserRepositoryPort {

	private final UserDetailsService userDetailsService;

	public InMemoryUserRepositoryAdapter(UserDetailsService userDetailsService) {
		this.userDetailsService = userDetailsService;
	}

	@Override
	public Optional<DemoUser> findByUserid(String userid) {
		try {
			UserDetails user = userDetailsService.loadUserByUsername(userid);
			return Optional.of(new DemoUser(user.getUsername(), user.getUsername()));
		} catch (UsernameNotFoundException e) {
			return Optional.empty();
		}
	}
}

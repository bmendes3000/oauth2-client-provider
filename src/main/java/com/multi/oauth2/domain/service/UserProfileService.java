package com.multi.oauth2.domain.service;

import org.springframework.stereotype.Service;

import com.multi.oauth2.domain.exception.UserNotFoundException;
import com.multi.oauth2.domain.model.DemoUser;
import com.multi.oauth2.domain.ports.in.UserProfileUseCase;
import com.multi.oauth2.domain.ports.out.UserRepositoryPort;

/** Perfil do usuário dono do token. */
@Service
public class UserProfileService implements UserProfileUseCase {

	private final UserRepositoryPort users;

	public UserProfileService(UserRepositoryPort users) {
		this.users = users;
	}

	@Override
	public DemoUser findByUserid(String userid) {
		return users.findByUserid(userid).orElseThrow(() -> new UserNotFoundException(userid));
	}
}

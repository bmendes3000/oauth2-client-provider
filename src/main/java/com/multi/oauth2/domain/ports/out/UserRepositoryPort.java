package com.multi.oauth2.domain.ports.out;

import java.util.Optional;

import com.multi.oauth2.domain.model.DemoUser;

/** Leitura de usuários (login e perfil). */
public interface UserRepositoryPort {

	Optional<DemoUser> findByUserid(String userid);
}

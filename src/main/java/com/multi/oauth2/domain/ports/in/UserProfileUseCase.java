package com.multi.oauth2.domain.ports.in;

import com.multi.oauth2.domain.model.DemoUser;

/** Perfil do usuário dono do token (o antigo {@code ResourceController}). */
public interface UserProfileUseCase {

	DemoUser findByUserid(String userid);
}

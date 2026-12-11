package com.multi.oauth2.domain.ports.out;

import com.multi.oauth2.domain.model.DemoUser;

/**
 * Busca do perfil do usuário no recurso protegido, com o access token do
 * cliente de demonstração (o antigo {@code myinfo.jsp}).
 */
public interface UserInfoClientPort {

	DemoUser fetchMyInfo();
}

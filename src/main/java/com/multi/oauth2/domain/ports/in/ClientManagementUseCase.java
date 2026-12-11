package com.multi.oauth2.domain.ports.in;

import java.util.List;

import com.multi.oauth2.domain.model.NewClientRegistration;
import com.multi.oauth2.domain.model.RegisteredClientCredentials;
import com.multi.oauth2.domain.model.RegisteredOAuthClient;

/** Cadastro, listagem, consulta e remoção de clientes (o antigo {@code ClientController}). */
public interface ClientManagementUseCase {

	RegisteredClientCredentials register(NewClientRegistration registration);

	List<RegisteredOAuthClient> list();

	RegisteredOAuthClient findByClientId(String clientId);

	void deleteByClientId(String clientId);
}

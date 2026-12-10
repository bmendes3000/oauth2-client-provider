package com.multi.oauth2.domain.ports.out;

import java.util.List;
import java.util.Optional;

import com.multi.oauth2.domain.model.NewClientRegistration;
import com.multi.oauth2.domain.model.RegisteredClientCredentials;
import com.multi.oauth2.domain.model.RegisteredOAuthClient;

/**
 * Persistência de clientes OAuth2. A implementação usa o
 * {@code RegisteredClientRepository} do Authorization Server, então um
 * cliente cadastrado aqui já pode pedir tokens no mesmo instante.
 */
public interface ClientRepositoryPort {

	/** Gera client_id e segredo, persiste o cliente e devolve o segredo uma única vez. */
	RegisteredClientCredentials save(NewClientRegistration registration);

	Optional<RegisteredOAuthClient> findByClientId(String clientId);

	List<RegisteredOAuthClient> findAll();

	void deleteByClientId(String clientId);
}

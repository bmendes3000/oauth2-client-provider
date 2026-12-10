package com.multi.oauth2.adapters.in.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.multi.oauth2.adapters.in.web.dto.ClientRegistrationRequest;
import com.multi.oauth2.adapters.in.web.dto.ClientRegistrationResponse;
import com.multi.oauth2.adapters.in.web.dto.ClientSummaryResponse;
import com.multi.oauth2.adapters.in.web.mapper.ClientWebMapper;
import com.multi.oauth2.domain.model.RegisteredClientCredentials;
import com.multi.oauth2.domain.ports.in.ClientManagementUseCase;

import jakarta.validation.Valid;

/**
 * Administração de clientes (o antigo {@code ClientController}:
 * {@code clientlist.do}, {@code detailclient.do}, {@code insertclient.do} e
 * {@code deleteclient.do}). Exige sessão autenticada.
 */
@RestController
@RequestMapping("/admin/clients")
public class AdminClientController {

	private final ClientManagementUseCase clients;
	private final ClientWebMapper mapper;

	public AdminClientController(ClientManagementUseCase clients, ClientWebMapper mapper) {
		this.clients = clients;
		this.mapper = mapper;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ClientRegistrationResponse register(@Valid @RequestBody ClientRegistrationRequest request,
			Authentication authentication) {
		RegisteredClientCredentials credentials =
				clients.register(mapper.toDomain(request, authentication.getName()));
		return mapper.toRegistrationResponse(credentials);
	}

	@GetMapping
	public List<ClientSummaryResponse> list() {
		return clients.list().stream().map(mapper::toSummary).toList();
	}

	@GetMapping("/{clientId}")
	public ClientSummaryResponse find(@PathVariable String clientId) {
		return mapper.toSummary(clients.findByClientId(clientId));
	}

	@DeleteMapping("/{clientId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable String clientId) {
		clients.deleteByClientId(clientId);
	}
}

package com.multi.oauth2.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.multi.oauth2.domain.exception.ClientNotFoundException;
import com.multi.oauth2.domain.exception.InvalidScopeException;
import com.multi.oauth2.domain.model.NewClientRegistration;
import com.multi.oauth2.domain.model.RegisteredClientCredentials;
import com.multi.oauth2.domain.model.RegisteredOAuthClient;
import com.multi.oauth2.domain.ports.out.ClientRepositoryPort;
import com.multi.oauth2.domain.service.ClientManagementService;

@ExtendWith(MockitoExtension.class)
class ClientManagementServiceTest {

	@Mock
	private ClientRepositoryPort port;

	private ClientManagementService service;

	@BeforeEach
	void setUp() {
		service = new ClientManagementService(port);
	}

	@Test
	void registerDelegatesToPortWhenValid() {
		NewClientRegistration registration = new NewClientRegistration(
				"App", "desc", "http://localhost:8080", "W", "demo",
				"http://localhost:8080/callback", Set.of("personalinfo"));
		RegisteredOAuthClient client = new RegisteredOAuthClient(
				"id", "client-id", "App", "desc", "http://localhost:8080", "W", "demo",
				"http://localhost:8080/callback", Set.of("personalinfo"), Instant.now());
		RegisteredClientCredentials credentials = new RegisteredClientCredentials(client, "raw-secret");
		when(port.save(registration)).thenReturn(credentials);

		assertThat(service.register(registration)).isEqualTo(credentials);
	}

	@Test
	void registerRejectsUnknownScopeWithoutTouchingThePort() {
		NewClientRegistration registration = new NewClientRegistration(
				"App", null, null, null, "demo",
				"http://localhost:8080/callback", Set.of("escopo-invalido"));

		assertThatThrownBy(() -> service.register(registration)).isInstanceOf(InvalidScopeException.class);
		verifyNoInteractions(port);
	}

	@Test
	void registerRejectsNonHttpRedirectUri() {
		NewClientRegistration registration = new NewClientRegistration(
				"App", null, null, null, "demo", "ftp://example.com/callback", Set.of("personalinfo"));

		assertThatThrownBy(() -> service.register(registration)).isInstanceOf(IllegalArgumentException.class);
		verifyNoInteractions(port);
	}

	@Test
	void registerRejectsBlankNameAndEmptyScopes() {
		assertThatThrownBy(() -> service.register(new NewClientRegistration(
				" ", null, null, null, "demo", "http://localhost:8080/callback", Set.of("personalinfo"))))
				.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> service.register(new NewClientRegistration(
				"App", null, null, null, "demo", "http://localhost:8080/callback", Set.of())))
				.isInstanceOf(IllegalArgumentException.class);
		verifyNoInteractions(port);
	}

	@Test
	void findMissingClientThrows() {
		when(port.findByClientId("x")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.findByClientId("x")).isInstanceOf(ClientNotFoundException.class);
	}

	@Test
	void listDelegatesToPort() {
		when(port.findAll()).thenReturn(List.of());

		assertThat(service.list()).isEmpty();
	}

	@Test
	void deleteMissingClientThrowsAndDoesNotDelete() {
		when(port.findByClientId("x")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.deleteByClientId("x")).isInstanceOf(ClientNotFoundException.class);
		verify(port, never()).deleteByClientId(anyString());
	}
}

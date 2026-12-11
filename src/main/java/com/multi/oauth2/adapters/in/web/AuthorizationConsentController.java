package com.multi.oauth2.adapters.in.web;

import java.security.Principal;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsent;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.multi.oauth2.domain.model.OAuthScope;

/**
 * Página de consentimento (a antiga {@code auth/auth.jsp}, com "permitir" e
 * "negar"). O servidor de autorização redireciona para cá quando o cliente
 * exige consentimento; a decisão volta por POST para
 * {@code /oauth2/authorize} — sem scope, a resposta é
 * {@code error=access_denied}.
 */
@Controller
public class AuthorizationConsentController {

	private final RegisteredClientRepository registeredClientRepository;
	private final OAuth2AuthorizationConsentService authorizationConsentService;

	public AuthorizationConsentController(RegisteredClientRepository registeredClientRepository,
			OAuth2AuthorizationConsentService authorizationConsentService) {
		this.registeredClientRepository = registeredClientRepository;
		this.authorizationConsentService = authorizationConsentService;
	}

	@GetMapping("/oauth2/consent")
	public String consent(Principal principal, Model model,
			@RequestParam(OAuth2ParameterNames.CLIENT_ID) String clientId,
			@RequestParam(OAuth2ParameterNames.SCOPE) String scope,
			@RequestParam(OAuth2ParameterNames.STATE) String state) {
		RegisteredClient registeredClient = registeredClientRepository.findByClientId(clientId);
		if (registeredClient == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cliente desconhecido: " + clientId);
		}
		OAuth2AuthorizationConsent authorizationConsent = authorizationConsentService.findById(
				registeredClient.getId(), principal.getName());
		Set<String> authorizedScopes = authorizationConsent != null
				? authorizationConsent.getScopes() : Set.of();
		Set<String> scopesToApprove = new LinkedHashSet<>();
		Set<String> scopesPreviouslyApproved = new LinkedHashSet<>();
		for (String requestedScope : StringUtils.delimitedListToStringArray(scope, " ")) {
			if (authorizedScopes.contains(requestedScope)) {
				scopesPreviouslyApproved.add(requestedScope);
			} else {
				scopesToApprove.add(requestedScope);
			}
		}
		model.addAttribute("clientId", clientId);
		model.addAttribute("clientName", registeredClient.getClientName());
		model.addAttribute("principalName", principal.getName());
		model.addAttribute("state", state);
		model.addAttribute("scopes", withDescription(scopesToApprove));
		model.addAttribute("previouslyApprovedScopes", withDescription(scopesPreviouslyApproved));
		return "consent";
	}

	private static Set<ScopeWithDescription> withDescription(Set<String> scopes) {
		return scopes.stream()
				.map(scope -> new ScopeWithDescription(scope, OAuthScope.descriptionOf(scope)))
				.collect(Collectors.toCollection(LinkedHashSet::new));
	}

	public record ScopeWithDescription(String scope, String description) {
	}
}

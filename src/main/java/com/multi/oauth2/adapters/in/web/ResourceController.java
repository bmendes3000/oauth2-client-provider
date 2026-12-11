package com.multi.oauth2.adapters.in.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.multi.oauth2.domain.model.DemoUser;
import com.multi.oauth2.domain.ports.in.UserProfileUseCase;

/**
 * Recurso protegido (o antigo {@code ResourceController}:
 * {@code GET /resource/myinfo.do}). Exige access token JWT com o scope
 * {@code personalinfo} — no original, o {@code OAuth2Interceptor} conferia
 * o scope do token antes de devolver os dados do usuário.
 */
@RestController
@RequestMapping("/resource")
public class ResourceController {

	private final UserProfileUseCase users;

	public ResourceController(UserProfileUseCase users) {
		this.users = users;
	}

	@GetMapping("/myinfo")
	public DemoUser myInfo(@AuthenticationPrincipal Jwt jwt) {
		return users.findByUserid(jwt.getSubject());
	}
}

package com.multi.oauth2.adapters.in.web;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Página inicial (a antiga {@code index.jsp} do cliente). */
@Controller
public class HomeController {

	@GetMapping("/")
	public String index(Authentication authentication, Model model) {
		boolean authenticated = authentication != null && authentication.isAuthenticated()
				&& !(authentication instanceof AnonymousAuthenticationToken);
		model.addAttribute("authenticated", authenticated);
		model.addAttribute("username", authenticated ? authentication.getName() : null);
		return "index";
	}
}

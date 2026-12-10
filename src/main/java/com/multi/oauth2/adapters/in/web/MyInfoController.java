package com.multi.oauth2.adapters.in.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.multi.oauth2.domain.ports.out.UserInfoClientPort;

/**
 * Página "Minhas informações" do cliente de demonstração (o antigo
 * {@code myinfo.jsp}). Sem cliente autorizado na sessão, redireciona para
 * o início do fluxo OAuth2.
 */
@Controller
public class MyInfoController {

	private final UserInfoClientPort userInfoClient;

	public MyInfoController(UserInfoClientPort userInfoClient) {
		this.userInfoClient = userInfoClient;
	}

	@GetMapping("/myinfo")
	public String myInfo(Model model) {
		try {
			model.addAttribute("user", userInfoClient.fetchMyInfo());
			return "myinfo";
		} catch (IllegalStateException e) {
			return "redirect:/oauth2/authorization/demo-client";
		}
	}
}

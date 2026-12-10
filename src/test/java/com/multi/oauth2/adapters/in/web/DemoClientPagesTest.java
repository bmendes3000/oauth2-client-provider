package com.multi.oauth2.adapters.in.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** Página inicial e página "Minhas informações" do cliente de demonstração. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DemoClientPagesTest {

	@Autowired
	private MockMvc mvc;

	@Test
	void homeIsPublic() throws Exception {
		mvc.perform(get("/")).andExpect(status().isOk());
	}

	@Test
	void myInfoRedirectsAnonymousToLogin() throws Exception {
		mvc.perform(get("/myinfo"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("**/login"));
	}

	@Test
	void myInfoWithoutAuthorizedClientStartsOAuthFlow() throws Exception {
		// Logado por formulário, sem cliente OAuth2 autorizado na sessão:
		// a página redireciona para o início do fluxo de autorização.
		MockHttpSession session = login();

		mvc.perform(get("/myinfo").session(session))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("**/oauth2/authorization/demo-client"));
	}

	private MockHttpSession login() throws Exception {
		MvcResult result = mvc.perform(formLogin().user("demo").password("test-demo-password")).andReturn();
		return (MockHttpSession) result.getRequest().getSession(false);
	}
}

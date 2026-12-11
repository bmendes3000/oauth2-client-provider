package com.multi.oauth2.adapters.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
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
				.andExpect(redirectedUrl("/login"));
	}

	@Test
	void myInfoWithoutAuthorizedClientStartsOAuthFlow() throws Exception {
		// Logado por formulário, sem cliente OAuth2 autorizado na sessão:
		// o OAuth2AuthorizedClientManager lança ClientAuthorizationRequiredException
		// e o OAuth2AuthorizationRequestRedirectFilter a intercepta e redireciona
		// DIRETO para o endpoint de autorização (não passa por
		// /oauth2/authorization/demo-client). A URL é absoluta e o state é
		// gerado, por isso a asserção é sobre a string, não sobre padrão Ant
		// (padrões com prefixo ** não casam nessa versão do Spring).
		MockHttpSession session = login();

		MvcResult result = mvc.perform(get("/myinfo").session(session))
				.andExpect(status().is3xxRedirection())
				.andReturn();
		String redirectedUrl = result.getResponse().getRedirectedUrl();
		assertThat(redirectedUrl).contains("/oauth2/authorize?response_type=code");
		assertThat(redirectedUrl).contains("client_id=demo-client");
	}

	private MockHttpSession login() throws Exception {
		MvcResult result = mvc.perform(formLogin().user("demo").password("test-demo-password")).andReturn();
		return (MockHttpSession) result.getRequest().getSession(false);
	}
}

package com.multi.oauth2.adapters.in.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** Página de consentimento (a antiga {@code auth/auth.jsp}). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ConsentControllerTest {

	@Autowired
	private MockMvc mvc;

	@Test
	void consentPageRendersForAuthenticatedUser() throws Exception {
		MockHttpSession session = login();

		mvc.perform(get("/oauth2/consent").session(session)
						.queryParam("client_id", "demo-client")
						.queryParam("scope", "openid personalinfo")
						.queryParam("state", "abc"))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("clientName"))
				.andExpect(model().attributeExists("scopes"))
				.andExpect(content().string(Matchers.containsString("Demo Client")));
	}

	@Test
	void consentPageRedirectsAnonymousToLogin() throws Exception {
		mvc.perform(get("/oauth2/consent")
						.queryParam("client_id", "demo-client")
						.queryParam("scope", "openid")
						.queryParam("state", "abc"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("**/login"));
	}

	private MockHttpSession login() throws Exception {
		MvcResult result = mvc.perform(formLogin().user("demo").password("test-demo-password")).andReturn();
		return (MockHttpSession) result.getRequest().getSession(false);
	}
}

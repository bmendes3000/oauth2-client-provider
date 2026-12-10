package com.multi.oauth2.adapters.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

/** API de administração de clientes (o antigo {@code ClientController}). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminClientControllerTest {

	@Autowired
	private MockMvc mvc;

	@Test
	void unauthenticatedPostIsRedirectedToLogin() throws Exception {
		mvc.perform(post("/admin/clients").with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"clientName":"App","redirectUri":"http://localhost:8080/callback","scopes":["personalinfo"]}"""))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("**/login"));
	}

	@Test
	void registerListGetAndDeleteClient() throws Exception {
		MockHttpSession session = login();

		MvcResult created = mvc.perform(post("/admin/clients").session(session).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"clientName":"App Teste","description":"desc","clientUrl":"http://localhost:8080","clientType":"W","redirectUri":"http://localhost:8080/callback","scopes":["personalinfo","calendar"]}"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.clientId").exists())
				.andExpect(jsonPath("$.clientSecret").exists())
				.andExpect(jsonPath("$.clientName").value("App Teste"))
				.andExpect(jsonPath("$.scopes").isArray())
				.andReturn();
		String clientId = JsonPath.read(created.getResponse().getContentAsString(), "$.clientId");

		MvcResult list = mvc.perform(get("/admin/clients").session(session))
				.andExpect(status().isOk())
				.andReturn();
		assertThat(list.getResponse().getContentAsString()).contains(clientId);

		mvc.perform(get("/admin/clients/{clientId}", clientId).session(session))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.clientName").value("App Teste"))
				.andExpect(jsonPath("$.clientSecret").doesNotExist());

		mvc.perform(delete("/admin/clients/{clientId}", clientId).session(session).with(csrf()))
				.andExpect(status().isNoContent());

		mvc.perform(get("/admin/clients/{clientId}", clientId).session(session))
				.andExpect(status().isNotFound());
	}

	@Test
	void registerWithUnknownScopeReturns400() throws Exception {
		MockHttpSession session = login();

		mvc.perform(post("/admin/clients").session(session).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"clientName":"App","redirectUri":"http://localhost:8080/callback","scopes":["escopo-invalido"]}"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("invalid_request"));
	}

	@Test
	void deleteUnknownClientReturns404() throws Exception {
		MockHttpSession session = login();

		mvc.perform(delete("/admin/clients/{clientId}", "nao-existe").session(session).with(csrf()))
				.andExpect(status().isNotFound());
	}

	private MockHttpSession login() throws Exception {
		MvcResult result = mvc.perform(formLogin().user("demo").password("test-demo-password")).andReturn();
		return (MockHttpSession) result.getRequest().getSession(false);
	}
}

package com.multi.oauth2.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.multi.oauth2.domain.exception.InvalidScopeException;
import com.multi.oauth2.domain.model.OAuthScope;

class OAuthScopeTest {

	@Test
	void knownScopesResolve() {
		assertThat(OAuthScope.fromName("personalinfo")).isEqualTo(OAuthScope.PERSONALINFO);
		assertThat(OAuthScope.fromName("calendar")).isEqualTo(OAuthScope.CALENDAR);
	}

	@Test
	void unknownScopeThrowsInvalidScope() {
		assertThatThrownBy(() -> OAuthScope.fromName("escopo-invalido"))
				.isInstanceOf(InvalidScopeException.class);
	}

	@Test
	void allScopesAreTheSixOriginalOnes() {
		assertThat(OAuthScope.allNames()).containsExactlyInAnyOrder(
				"personalinfo", "reademail", "sendemail", "readboard", "writeboard", "calendar");
	}

	@Test
	void everyScopeHasADescription() {
		for (OAuthScope scope : OAuthScope.values()) {
			assertThat(scope.description()).isNotBlank();
			assertThat(OAuthScope.descriptionOf(scope.scope())).isEqualTo(scope.description());
		}
	}

	@Test
	void openidHasADescriptionForTheConsentPage() {
		assertThat(OAuthScope.descriptionOf("openid")).contains("OpenID Connect");
	}
}

package com.multi.oauth2.domain.model;

/** Usuário do provedor (o antigo {@code UserVO}: userid, username). A senha nunca sai daqui. */
public record DemoUser(String userid, String username) {
}

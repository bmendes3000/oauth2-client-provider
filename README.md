# OAuth2 Client & Provider

Servidor de autorização OAuth 2.1 / OpenID Connect e cliente de demonstração, em
**Java 25** e **Spring Boot 4.2.0**. É a reescrita do projeto original de 2012–2014,
que tinha dois WARs Eclipse — `oauth2provider` (Spring 3.1 + iBatis + Oracle, com
uma implementação própria de OAuth2) e `oauth2client` (JSPs + commons-httpclient 3.1)
— agora sobre o **Spring Authorization Server** (parte do Spring Security 7.2),
com layout hexagonal, JUnit 5 e persistência JDBC em H2.

> Este repositório era um projeto de estudo ("criado para aprendizado e divulgação
> como exemplo em projetos que pretendem usar este protocolo", dizia o ReadMe
> original). A reescrita mantém esse espírito: tudo roda localmente com um comando
> e demonstra o fluxo completo de `authorization_code` + `refresh_token`.

## O que o projeto faz

Uma única aplicação (porta 8080) com três papéis:

| Papel | O que é | Endpoints |
|---|---|---|
| **Servidor de autorização** | Emite tokens JWT assinados (RS256) | `/.well-known/openid-configuration`, `/oauth2/authorize`, `/oauth2/token`, `/oauth2/jwks`, `/oauth2/introspect`, `/oauth2/revoke`, `/userinfo` |
| **Cliente de demonstração** | Faz login OAuth2 e chama o recurso protegido | `/`, `/myinfo`, `/oauth2/authorization/demo-client` |
| **Recurso protegido** | Devolve o perfil do usuário dono do token | `GET /resource/myinfo` (scope `personalinfo`) |

Além disso, a **administração de clientes** (o antigo `ClientController`):
`POST/GET/DELETE /admin/clients` — cadastrar, listar, consultar e remover clientes
OAuth2. O segredo é devolvido **uma única vez** no cadastro; depois só o hash
BCrypt fica guardado.

## Como rodar

```bash
./mvnw -B verify   # build + testes
./mvnw spring-boot:run
```

Abra <http://localhost:8080>, clique em **Entrar com OAuth2**, entre com o usuário
de demonstração e autorize os scopes na tela de consentimento. Depois, **Minhas
informações** mostra o perfil devolvido pelo recurso protegido.

Usuário e cliente de demonstração (só para desenvolvimento — troque por variáveis
de ambiente, ver abaixo):

| | Valor padrão de demonstração |
|---|---|
| Usuário | `demo` / `demo-password` |
| Cliente | `demo-client` / `demo-secret` |
| Redirect URI | `http://localhost:8080/login/oauth2/code/demo-client` |
| Scopes | `openid`, `personalinfo`, `reademail`, `sendemail`, `readboard`, `writeboard`, `calendar` |

## Fluxo OAuth2 (curl)

```bash
# 1. Descoberta
curl -s http://localhost:8080/.well-known/openid-configuration

# 2. Código de autorização: abra no navegador
# http://localhost:8080/oauth2/authorize?response_type=code&client_id=demo-client&redirect_uri=http://localhost:8080/login/oauth2/code/demo-client&scope=openid%20personalinfo&state=abc
# (login + consentimento, depois o navegador volta com ?code=...&state=abc)

# 3. Troca do código por tokens
curl -s -u demo-client:demo-secret -d grant_type=authorization_code \
  -d code=SEU_CODIGO -d redirect_uri=http://localhost:8080/login/oauth2/code/demo-client \
  http://localhost:8080/oauth2/token

# 4. Recurso protegido
curl -s -H "Authorization: Bearer SEU_ACCESS_TOKEN" http://localhost:8080/resource/myinfo

# 5. Renovar o access token
curl -s -u demo-client:demo-secret -d grant_type=refresh_token \
  -d refresh_token=SEU_REFRESH_TOKEN http://localhost:8080/oauth2/token
```

## Configuração (variáveis de ambiente)

| Variável | Padrão (demonstração) | Descrição |
|---|---|---|
| `OAUTH2_ISSUER` | `http://localhost:8080` | Emissor dos tokens (`iss`) e base das URLs |
| `DEMO_USERNAME` | `demo` | Usuário de demonstração |
| `DEMO_USER_PASSWORD` | `demo-password` | Senha do usuário (guardada com BCrypt) |
| `DEMO_CLIENT_ID` | `demo-client` | ID do cliente de demonstração |
| `DEMO_CLIENT_SECRET` | `demo-secret` | Segredo do cliente (guardado com BCrypt) |
| `DEMO_CLIENT_REDIRECT_URI` | `{issuer}/login/oauth2/code/demo-client` | Redirect URI registrada |
| `DATABASE_URL` / `DATABASE_USERNAME` / `DATABASE_PASSWORD` | H2 em memória | Banco JDBC (clientes, autorizações e tokens) |

> Mudar o segredo do cliente depois da primeira execução exige apagar a linha do
> cliente no banco (ou recriar o banco), pois o valor gravado é o hash BCrypt.

## Arquitetura

Layout hexagonal, pacote base `com.multi.oauth2`:

```
domain/model            DemoUser, OAuthScope, RegisteredOAuthClient, ...
domain/ports/in         ClientManagementUseCase, UserProfileUseCase
domain/ports/out        ClientRepositoryPort, UserRepositoryPort, UserInfoClientPort
domain/service          ClientManagementService, UserProfileService
adapters/in/web         Home, Login, Consentimento, Recurso, Cliente demo, Admin (REST)
adapters/out/persistence  RegisteredClientRepositoryAdapter (JDBC do Authorization Server)
adapters/out/users      InMemoryUserRepositoryAdapter
adapters/out/http       RestClientUserInfoAdapter (chama /resource/myinfo)
infrastructure/config   SecurityConfig (3 cadeias), AuthorizationServerConfig (JDBC),
                        DemoUserConfig, ClientSeeder
```

Segurança, em três cadeias de filtros: (1) endpoints do protocolo OAuth2/OIDC;
(2) `/resource/**`, só JWT e sem sessão (401 sem token, 403 sem o scope);
(3) páginas do navegador, com login por formulário e login OAuth2.

## O que mudou em relação ao original

| Original (2012–2014) | Agora |
|---|---|
| Spring 3.1.1, servlet 2.5, WAR no Tomcat, JSPs | Spring Boot 4.2.0, Java 25, jar executável, Thymeleaf |
| OAuth2 implementado à mão (`OAuth2Controller`, `OAuth2Util`, `OAuth2AccessTokenService`) | Spring Authorization Server (OAuth 2.1 / OIDC 1.0): `/oauth2/authorize`, `/oauth2/token`, `/oauth2/jwks`, `/oauth2/introspect`, `/oauth2/revoke`, descoberta |
| Tokens próprios: AES/ECB com chave fixa no código + HMAC-SHA256 truncado da senha em texto claro | JWT RS256 assinado; segredos e senhas com BCrypt |
| `USE_REFRESH_TOKEN=false` (caminho alternativo sem refresh) | `authorization_code` + `refresh_token` sempre; `password` e `client_credentials` não são oferecidos (o OAuth 2.1 removeu o `password`) |
| iBatis 2.0.8 + Oracle XE (`tbl_users`, `tbl_client`, `tbl_token`, função `GET_TIMESTAMP`) | JDBC + H2 (tabelas `oauth2_registered_client`, `oauth2_authorization`, `oauth2_authorization_consent`, criadas pelos scripts oficiais do jar) |
| Senhas `1234` em texto claro no SQL (`teste1`, `teste2`, `t1000`) | Um usuário de demonstração, senha por variável de ambiente, BCrypt |
| `client_id`/`client_secret` fixos no código e impressos na página | Cliente semeado por variável de ambiente; segredo devolvido uma só vez no cadastro via API |
| `commons-collections 3.2.1` (CVE-2015-7501), `jackson-mapper-asl 1.9.1`, `commons-httpclient 3.1`, `ojdbc14` | Removidos; só Maven Central, tudo por HTTPS |
| Repositórios Maven HTTP (`mesir.googlecode.com`, `repository.codehaus.org`) | Removidos |
| Scopes separados por vírgula | Scopes separados por espaço (padrão OAuth2); os seis scopes originais foram mantidos |
| `POST /oauth2/auth` com login + consentimento no mesmo formulário; `GET /resource/myinfo.do` com interceptor próprio | `GET /oauth2/authorize` + tela de consentimento `/oauth2/consent`; `GET /resource/myinfo` com JWT e scope `personalinfo` |
| Sem testes | 27 testes JUnit 5 (fluxo completo de `authorization_code`, refresh, 401/403, admin, consentimento, páginas) — todos em H2 em memória, sem serviço externo |
| Sem licença em arquivo (texto MIT dentro do ReadMe) | `LICENSE` (MIT), `SECURITY.md`, `.gitignore` expandido |

Decisões que valem nota:

- **PKCE desativado no cliente de demonstração** (`requireProofKey=false`): o
  original não tinha PKCE e o cliente é confidencial
  (`client_secret_basic`). Para clientes públicos, o padrão do servidor (PKCE
  obrigatório) continua valendo — basta registrar o cliente com
  `requireProofKey=true`.
- **Chave de assinatura gerada a cada inicialização**: os tokens emitidos antes
  de um reinício deixam de validar depois dele. Para produção, forneça uma
  `JWKSource` com chaves persistentes.
- **Consentimentos em memória** (o padrão do Boot); clientes e autorizações
  vão para o banco. O banco de desenvolvimento é H2 em memória: a cada
  reinício o cliente de demonstração é semeado de novo e os clientes criados
  pela API admin não sobrevivem. Para persistir, aponte `DATABASE_URL` para
  um H2 em arquivo ou outro banco.
- **Sem `client_credentials` para o cliente demo**: o fluxo de demonstração é
  centrado no usuário (`authorization_code` + `refresh_token`).

## Notas de estudo (issues originais)

As 4 issues abertas do repositório eram notas de estudo do Bruno, não bugs —
foram preservadas aqui em vez de apagadas:

1. **Diferenças SAML / OPEN ID / AUTH** (#1) —
   <https://translate.googleusercontent.com/translate_c?depth=1&hl=pt-BR&rurl=translate.google.com&sl=en&tl=pt-BR&u=http://stackoverflow.com/questions/2837553/saml-vs-federated-login-with-oauth&usg=ALkJrhjQ_X9Kquu7bc-dT1MBnnvaqYg9kg>
2. **Testes Oath 2** (#2) — <https://github.com/tiagodolphine/auth2client>
3. **Falhas e Motivações Oauth** (#3) — <http://hueniverse.com/2012/07/26/oauth-2-0-and-the-road-to-hell>
4. **Pass Scope for Callback Client** (#4) —
   <https://developer.bigcommerce.com/apps/callback> e
   <https://www.npmjs.org/package/simple-oauth2>

## Licença

MIT — ver `LICENSE`.

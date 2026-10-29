package tu.startup.market.gateway.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.util.ReflectionTestUtils;

import reactor.core.publisher.Mono;
import tu.startup.market.gateway.service.JwtService;

class AuthorizationHeaderFilterTest {

    private static final String REQUIRED_AUTHORITY = "message.read";

    private final JwtService jwtService = mock(JwtService.class);
    private AuthorizationHeaderFilter authorizationHeaderFilter;

    @BeforeEach
    void setUp() {
        authorizationHeaderFilter = new AuthorizationHeaderFilter();
        ReflectionTestUtils.setField(authorizationHeaderFilter, "jwtService", jwtService);
    }

    @Test
    void shouldRejectWhenNoAuthorizationHeader() {
        final GatewayFilter gatewayFilter = authorizationHeaderFilter.apply(configFor(REQUIRED_AUTHORITY));
        final MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/x").build());
        final GatewayFilterChain chain = mock(GatewayFilterChain.class);

        gatewayFilter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void shouldForbidWhenRequiredAuthorityIsMissing() {
        when(jwtService.decodeJwt("token")).thenReturn(jwtWithScopes(List.of("other.scope")));
        final GatewayFilter gatewayFilter = authorizationHeaderFilter.apply(configFor(REQUIRED_AUTHORITY));
        final MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/x").header("Authorization", "Bearer token").build());
        final GatewayFilterChain chain = mock(GatewayFilterChain.class);

        gatewayFilter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldContinueChainWhenRequiredAuthorityIsPresent() {
        when(jwtService.decodeJwt("token")).thenReturn(jwtWithScopes(List.of(REQUIRED_AUTHORITY)));
        final GatewayFilter gatewayFilter = authorizationHeaderFilter.apply(configFor(REQUIRED_AUTHORITY));
        final MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/x").header("Authorization", "Bearer token").build());
        final GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(exchange)).thenReturn(Mono.empty());

        gatewayFilter.filter(exchange, chain).block();

        verify(chain).filter(exchange);
    }

    @Test
    void shouldForbidWhenJwtCannotBeDecoded() {
        when(jwtService.decodeJwt(anyString())).thenThrow(new BadJwtException("invalid token"));
        final GatewayFilter gatewayFilter = authorizationHeaderFilter.apply(configFor(REQUIRED_AUTHORITY));
        final MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/x").header("Authorization", "Bearer bad-token").build());
        final GatewayFilterChain chain = mock(GatewayFilterChain.class);

        gatewayFilter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    private static AuthorizationHeaderFilter.Config configFor(final String authorities) {
        final AuthorizationHeaderFilter.Config config = new AuthorizationHeaderFilter.Config();
        config.setAuthorities(authorities);
        return config;
    }

    private static Jwt jwtWithScopes(final List<String> scopes) {
        return new Jwt("token", Instant.now(), Instant.now().plusSeconds(60),
                Map.of("alg", "none"), Map.of("scope", scopes));
    }
}


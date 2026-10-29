package tu.startup.market.gateway.web.handler;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.reactive.function.server.ServerRequest;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class UserHandlerTest {

    private final UserHandler handler = new UserHandler();

    @Test
    void shouldReturnSsoUserWhenAuthenticated() {
        final OAuth2User oAuth2User = mock(OAuth2User.class);
        when(oAuth2User.getName()).thenReturn("john.doe");
        final OAuth2AuthenticationToken token = new OAuth2AuthenticationToken(oAuth2User, Collections.emptyList(), "registration-id");

        final ServerRequest request = mock(ServerRequest.class);
        doReturn(Mono.just(token)).when(request).principal();

        StepVerifier.create(handler.getUserInfo(request))
                .expectNextMatches(response -> response.statusCode() == HttpStatus.OK)
                .verifyComplete();
    }

    @Test
    void shouldReturnUnauthorizedWhenNoPrincipal() {
        final ServerRequest request = mock(ServerRequest.class);
        when(request.principal()).thenReturn(Mono.empty());

        StepVerifier.create(handler.getUserInfo(request))
                .expectNextMatches(response -> response.statusCode() == HttpStatus.UNAUTHORIZED)
                .verifyComplete();
    }
}




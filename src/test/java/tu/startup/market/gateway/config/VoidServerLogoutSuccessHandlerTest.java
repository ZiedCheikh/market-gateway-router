package tu.startup.market.gateway.config;

import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.server.WebFilterExchange;

import reactor.test.StepVerifier;

class VoidServerLogoutSuccessHandlerTest {

    @Test
    void shouldCompleteWithoutEmittingAnyValue() {
        final VoidServerLogoutSuccessHandler handler = new VoidServerLogoutSuccessHandler();

        StepVerifier.create(handler.onLogoutSuccess(mock(WebFilterExchange.class), mock(Authentication.class)))
                .verifyComplete();
    }
}


package tu.startup.market.gateway.web.router;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Objects;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.reactive.function.server.HandlerFunction;
import org.springframework.web.reactive.function.server.HandlerStrategies;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import tu.startup.market.gateway.web.handler.UserHandler;

class UserRouterTest {

    @Test
    void shouldRouteGetUserSsoToUserHandler() {
        final UserHandler userHandler = mock(UserHandler.class);
        when(userHandler.getUserInfo(any())).thenReturn(ServerResponse.ok().build());
        final UserRouter userRouter = new UserRouter(userHandler);
        final RouterFunction<ServerResponse> routerFunction = userRouter.publicRoutes();

        final ServerRequest serverRequest = toServerRequest(MockServerHttpRequest.get("/user/sso").build());

        final HandlerFunction<ServerResponse> handlerFunction = routerFunction.route(serverRequest).block();
        Objects.requireNonNull(handlerFunction).handle(serverRequest).block();

        verify(userHandler).getUserInfo(any());
    }

    @Test
    void shouldNotMatchOtherPaths() {
        final UserHandler userHandler = mock(UserHandler.class);
        final UserRouter userRouter = new UserRouter(userHandler);
        final RouterFunction<ServerResponse> routerFunction = userRouter.publicRoutes();

        final ServerRequest serverRequest = toServerRequest(MockServerHttpRequest.get("/other").build());

        assertThat(routerFunction.route(serverRequest).blockOptional()).isEmpty();
    }

    @Test
    void shouldExposeResourcesBean() {
        final UserRouter userRouter = new UserRouter(mock(UserHandler.class));
        assertThat(userRouter.resources()).isNotNull();
    }

    private static ServerRequest toServerRequest(final MockServerHttpRequest request) {
        final MockServerWebExchange exchange = MockServerWebExchange.from(request);
        return ServerRequest.create(exchange, HandlerStrategies.withDefaults().messageReaders());
    }
}


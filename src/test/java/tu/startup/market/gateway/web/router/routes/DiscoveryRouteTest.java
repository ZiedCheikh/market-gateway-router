package tu.startup.market.gateway.web.router.routes;

import static org.assertj.core.api.Assertions.assertThat;
import static tu.startup.market.gateway.web.router.routes.support.RouteTestSupport.check;
import static tu.startup.market.gateway.web.router.routes.support.RouteTestSupport.withContext;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;

import tu.startup.market.gateway.filter.AuthorizationHeaderFilter;
import tu.startup.market.gateway.web.router.routes.support.RouteTestSupport;
import tu.startup.market.gateway.web.router.routes.support.RouteTestSupport.RouteCheck;

class DiscoveryRouteTest {

    private static final String DISCOVERY_URI = "http://localhost:8010";
    private static final String DISCOVERY_PATH = "/market/discovery/apps";
    private final AuthorizationHeaderFilter authorizationHeaderFilter = new AuthorizationHeaderFilter();

    @Test
    void shouldMatchGetOnDiscoveryPath() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get(DISCOVERY_PATH).build());

        final RouteCheck result = check(DiscoveryRoute.marketDiscoveryRoute(authorizationHeaderFilter), exchange);

        assertThat(result).isEqualTo(new RouteCheck(true, DISCOVERY_URI, DISCOVERY_PATH, false));
    }

    @Test
    void shouldNotMatchPostRequest() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post(DISCOVERY_PATH).build());

        final RouteCheck result = check(DiscoveryRoute.marketDiscoveryRoute(authorizationHeaderFilter), exchange);

        assertThat(result.matched()).isFalse();
    }

    @Test
    void shouldTriggerAuthorizationFilterWhenNoAuthorizationHeader() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get(DISCOVERY_PATH).build());

        // AuthorizationHeaderFilter short-circuits the chain and responds UNAUTHORIZED
        // when no Authorization header is present, without reaching the terminal chain.
        final HttpStatus status = withContext(context -> {
            final Route route = RouteTestSupport.buildRoute(context,
                    DiscoveryRoute.marketDiscoveryRoute(authorizationHeaderFilter));
            RouteTestSupport.runFilters(route, exchange);
            return (HttpStatus) exchange.getResponse().getStatusCode();
        });

        assertThat(status).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}




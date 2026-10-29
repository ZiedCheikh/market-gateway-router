package tu.startup.market.gateway.web.router.routes;

import static org.assertj.core.api.Assertions.assertThat;
import static tu.startup.market.gateway.web.router.routes.support.RouteTestSupport.check;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;

import tu.startup.market.gateway.web.router.routes.support.RouteTestSupport.RouteCheck;

class PortalRouteTest {

    private static final String PORTAL_URL = "http://portal-host:4200";

    @Test
    void shouldMatchGetUnderPortalPath() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/portal/index.html").build());

        final RouteCheck result = check(PortalRoute.marketPortalRoute(PORTAL_URL), exchange);

        assertThat(result).isEqualTo(new RouteCheck(true, PORTAL_URL, "/portal/index.html", false));
    }

    @Test
    void shouldMatchPostUnderPortalPath() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/portal/anything").build());

        final RouteCheck result = check(PortalRoute.marketPortalRoute(PORTAL_URL), exchange);

        assertThat(result.matched()).isTrue();
    }

    @Test
    void shouldNotMatchOutsidePortalPath() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/market/api/v1/sales").build());

        final RouteCheck result = check(PortalRoute.marketPortalRoute(PORTAL_URL), exchange);

        assertThat(result.matched()).isFalse();
    }

    @Test
    void shouldRewritePortalPathBySegment() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/portal/assets/app.js").build());

        final RouteCheck result = check(PortalRoute.marketPortalRoute(PORTAL_URL), exchange);

        assertThat(result.rewrittenPath()).isEqualTo("/portal/assets/app.js");
    }
}




package tu.startup.market.gateway.web.router.routes;

import static org.assertj.core.api.Assertions.assertThat;
import static tu.startup.market.gateway.web.router.routes.support.RouteTestSupport.check;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;

import tu.startup.market.gateway.web.router.routes.support.RouteTestSupport.RouteCheck;

class OrderRouteTest {

    private static final String ORDERS_URI = "lb://market-orders";

    @Test
    void shouldMatchAndRewriteOrderByStatusRoute() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/market/api/v1/orders/status/PENDING").header("Cookie", "JSESSIONID=1").build());

        final RouteCheck result = check(OrderRoute.orderByStatusRoute(), exchange);

        assertThat(result).isEqualTo(new RouteCheck(true, ORDERS_URI, "/market/api/v1/orders/status/PENDING", false));
    }

    @Test
    void shouldNotMatchOrderByStatusRouteForPost() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/market/api/v1/orders/status/PENDING").build());

        final RouteCheck result = check(OrderRoute.orderByStatusRoute(), exchange);

        assertThat(result.matched()).isFalse();
    }

    @Test
    void shouldMatchAndRewriteOrderForCustomerRoute() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/market/api/v1/orders/customer/c-1").build());

        final RouteCheck result = check(OrderRoute.orderForCustomerRoute(), exchange);

        assertThat(result).isEqualTo(new RouteCheck(true, ORDERS_URI, "/market/api/v1/orders/customer/c-1", false));
    }

    @Test
    void shouldMatchAndRewriteOrderByKeyRoute() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/market/api/v1/orders/id-1/42").build());

        final RouteCheck result = check(OrderRoute.orderByKeyRoute(), exchange);

        assertThat(result).isEqualTo(new RouteCheck(true, ORDERS_URI, "/market/api/v1/orders/id-1/42", false));
    }

    @Test
    void shouldMatchAndRewriteOrderSaveRoute() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/market/api/v1/orders").build());

        final RouteCheck result = check(OrderRoute.orderSaveRoute(), exchange);

        assertThat(result).isEqualTo(new RouteCheck(true, ORDERS_URI, "/market/api/v1/orders", false));
    }

    @Test
    void shouldNotMatchOrderSaveRouteForGet() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/market/api/v1/orders").build());

        final RouteCheck result = check(OrderRoute.orderSaveRoute(), exchange);

        assertThat(result.matched()).isFalse();
    }
}




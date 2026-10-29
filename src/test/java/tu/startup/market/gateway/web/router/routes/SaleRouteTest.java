package tu.startup.market.gateway.web.router.routes;

import static org.assertj.core.api.Assertions.assertThat;
import static tu.startup.market.gateway.web.router.routes.support.RouteTestSupport.check;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;

import tu.startup.market.gateway.web.router.routes.support.RouteTestSupport.RouteCheck;

class SaleRouteTest {

    private static final String SALES_SERVICE_URI = "lb://market-sales";
    private static final String SALE_IDENTIFY_PATH = "/market/api/v1/sales/identify-1";

    @Test
    void shouldMatchAndRewriteSalesByStatusRoute() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/market/api/v1/sales/status/DRAFT").build());

        final RouteCheck result = check(SaleRoute.salesByStatusRoute(SALES_SERVICE_URI), exchange);

        assertThat(result).isEqualTo(new RouteCheck(true, SALES_SERVICE_URI, "/market/api/v1/sales/status/DRAFT", false));
    }

    @Test
    void shouldMatchAndRewriteSaleSaveRoute() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/market/api/v1/sales").build());

        final RouteCheck result = check(SaleRoute.saleSaveRoute(SALES_SERVICE_URI), exchange);

        assertThat(result).isEqualTo(new RouteCheck(true, SALES_SERVICE_URI, "/market/api/v1/sales", false));
    }

    @Test
    void shouldMatchAndRewriteSaleUpdateRoute() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.put(SALE_IDENTIFY_PATH).build());

        final RouteCheck result = check(SaleRoute.saleUpdateRoute(SALES_SERVICE_URI), exchange);

        assertThat(result).isEqualTo(new RouteCheck(true, SALES_SERVICE_URI, SALE_IDENTIFY_PATH, false));
    }

    @Test
    void shouldMatchAndRewriteSaleByIdRoute() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get(SALE_IDENTIFY_PATH).build());

        final RouteCheck result = check(SaleRoute.saleByIdRoute(SALES_SERVICE_URI), exchange);

        assertThat(result).isEqualTo(new RouteCheck(true, SALES_SERVICE_URI, SALE_IDENTIFY_PATH, false));
    }

    @Test
    void shouldNotMatchSaleByIdRouteForPost() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post(SALE_IDENTIFY_PATH).build());

        final RouteCheck result = check(SaleRoute.saleByIdRoute(SALES_SERVICE_URI), exchange);

        assertThat(result.matched()).isFalse();
    }

    @Test
    void shouldMatchAndRewriteSaleUploadPosterRoute() {
        final ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post(SALE_IDENTIFY_PATH + "/poster").build());

        final RouteCheck result = check(SaleRoute.saleUploadPosterRoute(SALES_SERVICE_URI), exchange);

        assertThat(result).isEqualTo(new RouteCheck(true, SALES_SERVICE_URI, SALE_IDENTIFY_PATH + "/poster", false));
    }
}




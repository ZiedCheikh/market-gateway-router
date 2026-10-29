package tu.startup.market.gateway.web.router;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;

import tu.startup.market.gateway.filter.AuthorizationHeaderFilter;
import tu.startup.market.gateway.web.router.routes.support.RouteTestSupport;

class GatewayRoutesConfigTest {

    private static final String PORTAL_URL = "http://portal-host:4200";
    private static final String SALES_SERVICE_URI = "lb://market-sales";
    private static final String ORDERS_SERVICE_URI = "lb://market-orders";

    @Test
    void shouldBuildAllConfiguredRoutes() {
        final List<String> routeUris = RouteTestSupport.withContext(context -> {
            final GatewayRoutesConfig config = new GatewayRoutesConfig(PORTAL_URL, SALES_SERVICE_URI,
                    new AuthorizationHeaderFilter());
            final RouteLocatorBuilder builder = new RouteLocatorBuilder(context);
            final RouteLocator routeLocator = config.customRouteLocator(builder);
            final List<Route> routes = routeLocator.getRoutes().collectList().block();
            return routes == null ? List.of() : routes.stream().map(route -> route.getUri().toString()).toList();
        });

        assertThat(routeUris)
                .containsExactly(
                        PORTAL_URL,
                        "http://localhost:8010",
                        SALES_SERVICE_URI,
                        SALES_SERVICE_URI,
                        SALES_SERVICE_URI,
                        SALES_SERVICE_URI,
                        SALES_SERVICE_URI,
                        ORDERS_SERVICE_URI,
                        ORDERS_SERVICE_URI,
                        ORDERS_SERVICE_URI,
                        ORDERS_SERVICE_URI);
    }
}




package tu.startup.market.gateway.web.router.routes.support;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.webflux.autoconfigure.WebFluxProperties;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.RemoveRequestHeaderGatewayFilterFactory;
import org.springframework.cloud.gateway.filter.factory.RewritePathGatewayFilterFactory;
import org.springframework.cloud.gateway.filter.factory.TokenRelayGatewayFilterFactory;
import org.springframework.cloud.gateway.handler.predicate.MethodRoutePredicateFactory;
import org.springframework.cloud.gateway.handler.predicate.PathRoutePredicateFactory;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.Buildable;
import org.springframework.cloud.gateway.route.builder.PredicateSpec;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.security.oauth2.client.ReactiveOAuth2AuthorizedClientManager;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.function.Function;

/**
 * Builds real {@link Route} instances from the {@code Function<PredicateSpec, Buildable<Route>>}
 * factory methods declared in the {@code routes} package, by providing a minimal
 * {@link GenericApplicationContext} with only the gateway predicate/filter factory beans
 * that are actually used by the application routes. This allows unit testing route
 * predicates and filters without bootstrapping a full Spring application context.
 */
public final class RouteTestSupport {

    private static final ThreadLocal<ServerWebExchange> LAST_EXCHANGE = new ThreadLocal<>();

    private RouteTestSupport() {
    }

    /**
     * Result of exercising a route's predicate and filters against a given exchange.
     */
    public record RouteCheck(boolean matched, String uri, String rewrittenPath, boolean hasCookieHeader) {
    }

    public static RouteCheck check(final Function<PredicateSpec, Buildable<Route>> routeFn,
                                    final ServerWebExchange exchange) {
        return withContext(context -> {
            final Route route = buildRoute(context, routeFn);
            final boolean matched = matches(route, exchange);
            final ServerWebExchange resultExchange = matched ? runFilters(route, exchange) : exchange;
            return new RouteCheck(matched, route.getUri().toString(),
                    resultExchange.getRequest().getURI().getRawPath(),
                    resultExchange.getRequest().getHeaders().containsHeader("Cookie"));
        });
    }

    public static <T> T withContext(final Function<GenericApplicationContext, T> contextFunction) {
        try (GenericApplicationContext context = newContext()) {
            return contextFunction.apply(context);
        }
    }

    public static GenericApplicationContext newContext() {
        final GenericApplicationContext context = new GenericApplicationContext();
        context.refresh();
        context.getBeanFactory().registerSingleton("pathRoutePredicateFactory",
                new PathRoutePredicateFactory(new WebFluxProperties()));
        context.getBeanFactory().registerSingleton("methodRoutePredicateFactory", new MethodRoutePredicateFactory());
        context.getBeanFactory().registerSingleton("rewritePathGatewayFilterFactory", new RewritePathGatewayFilterFactory());
        context.getBeanFactory().registerSingleton("removeRequestHeaderGatewayFilterFactory",
                new RemoveRequestHeaderGatewayFilterFactory());
        context.getBeanFactory().registerSingleton("tokenRelayGatewayFilterFactory",
                new TokenRelayGatewayFilterFactory(emptyClientManagerProvider()));
        return context;
    }

    private static ObjectProvider<ReactiveOAuth2AuthorizedClientManager> emptyClientManagerProvider() {
        return new ObjectProvider<>() {
            @Override
            public ReactiveOAuth2AuthorizedClientManager getObject() {
                return null;
            }

            @Override
            public ReactiveOAuth2AuthorizedClientManager getObject(final Object... args) {
                return null;
            }

            @Override
            public ReactiveOAuth2AuthorizedClientManager getIfAvailable() {
                return null;
            }

            @Override
            public ReactiveOAuth2AuthorizedClientManager getIfUnique() {
                return null;
            }
        };
    }

    public static Route buildRoute(final GenericApplicationContext context,
                                   final Function<PredicateSpec, Buildable<Route>> routeFn) {
        final RouteLocatorBuilder builder = new RouteLocatorBuilder(context);
        final RouteLocator routeLocator = builder.routes().route(routeFn).build();
        return routeLocator.getRoutes().blockFirst();
    }

    public static boolean matches(final Route route, final ServerWebExchange exchange) {
        return Boolean.TRUE.equals(Mono.from(route.getPredicate().apply(exchange)).block());
    }

    /**
     * Runs the full filter chain of the given route against the supplied exchange and
     * returns the last exchange state observed, even if a filter short-circuits the
     * chain (e.g. an authorization filter rejecting the request) before reaching the
     * terminal chain.
     */
    public static ServerWebExchange runFilters(final Route route, final ServerWebExchange exchange) {
        final List<GatewayFilter> filters = route.getFilters();
        GatewayFilterChain chain = terminalChain();
        for (int i = filters.size() - 1; i >= 0; i--) {
            chain = wrap(filters.get(i), chain);
        }
        LAST_EXCHANGE.set(exchange);
        chain.filter(exchange).block();
        final ServerWebExchange result = LAST_EXCHANGE.get();
        LAST_EXCHANGE.remove();
        return result;
    }

    private static GatewayFilterChain wrap(final GatewayFilter filter, final GatewayFilterChain next) {
        return currentExchange -> {
            LAST_EXCHANGE.set(currentExchange);
            return filter.filter(currentExchange, next);
        };
    }


    private static GatewayFilterChain terminalChain() {
        return exchange -> {
            LAST_EXCHANGE.set(exchange);
            return Mono.empty();
        };
    }
}


package mediahub.api_gateway.api_gateway.configuration;

import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

	@Autowired
    private JwtUtil jwtUtil;

    //@Value("${spring.mediahub.app.jwtCookieName:jwt}")
    private String cookieName = "jwt";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {
        HttpCookie cookie = exchange.getRequest().getCookies().getFirst(cookieName);
        if (cookie != null && !cookie.getValue().isBlank() && !cookie.getValue().isEmpty()) {
            String token = cookie.getValue();
            try {
                var parsed = jwtUtil.validateToken(token);
                String userId = jwtUtil.getClaim(parsed, "userId");
                String email = jwtUtil.getSubject(parsed);
                String role = jwtUtil.getClaim(parsed, "role");
                System.out.println(userId+" "+email+" "+role);

                ServerHttpRequest mutatedRequest = exchange.getRequest()
                        .mutate()
                        .header("X-User-Id", userId)
                        .header("X-User-Email", email)
                        .header("X-User-Role", role)
                        .build();

                return chain.filter(exchange.mutate().request(mutatedRequest).build());

            } catch (JwtException e) {
                return chain.filter(exchange);
            }
        }

        // No cookie — forward without JWT
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -1; // High precedence
    }
}

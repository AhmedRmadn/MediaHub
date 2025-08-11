package mediahub.api_gateway.api_gateway.configuration;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {
	
    ///@Value("${spring.app.jwtSecret}")
    private String jwtSecret = "mySecretKey123912738aopsgjnspkmndfsopkvajoirjg94gf2opfng2moknm";
    
    private final Key key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));

    public Jws<Claims> validateToken(String token) throws JwtException {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token); // throws if invalid
    }

    public String getClaim(Jws<Claims> jws, String name) {
        return jws.getBody().get(name, String.class);
    }

    public String getSubject(Jws<Claims> jws) {
        return jws.getBody().getSubject();
    }

    public boolean isExpired(Jws<Claims> jws) {
        return jws.getBody().getExpiration().before(new Date());
    }
}

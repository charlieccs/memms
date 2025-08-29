package ha.org.hk.memms.component;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;

@Component
public class JwtComponent {

    @Value("${jwt.accessSalt}")
    private String accessSalt;

    @Value("${jwt.refreshSalt}")
    private String refreshSalt;

    @Value("${jwt.expire.accessToken}")
    private long accessTokenExpiration;

    @Value("${jwt.expire.refreshToken}")
    private long refreshTokenExpiration;


    // Access token
    public String generateAccessToken(Map<String, Object> claims) {
        return generateToken(claims, accessSalt, accessTokenExpiration);
    }

    public Map<String, Object> parseAccessToken(String token) {
        return parseToken(token, accessSalt);
    }

    // Refresh token
    public String generateRefreshToken(Map<String, Object> claims) {
        return generateToken(claims, refreshSalt, refreshTokenExpiration);
    }

    public Map<String, Object> parseRefreshToken(String token) {
        return parseToken(token, refreshSalt);
    }


    public Map<String, Object> parseToken(String token, String salt) {
        return JWT.require(Algorithm.HMAC256(salt))
                .build()
                .verify(token)
                .getClaim("claims")
                .asMap();
    }

    // Generate token
    public String generateToken(Map<String, Object> claims, String salt, long expiration) {
        return JWT.create()
                .withClaim("claims", claims)
                .withExpiresAt(new Date(System.currentTimeMillis() + expiration))
                .sign(Algorithm.HMAC256(salt));
    }
}

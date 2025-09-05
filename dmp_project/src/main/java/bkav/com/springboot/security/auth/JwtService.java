package bkav.com.springboot.security.auth;

import bkav.com.springboot.models.Dto.BearTokenLogin;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Date;

public class JwtService {

    private static final Logger LOGGER = LoggerFactory.getLogger(JwtService.class);

    public static DecodedJWT getClaims(String token) {
        DecodedJWT claims = null;
        try {
            claims = JWT.decode(token);

        } catch (Exception e) {
            LOGGER.error("Error decode jwt ", e);
        }
        return claims;
    }


    public static String createCustomTokenFromIdToken(DecodedJWT decoded, BearTokenLogin info, String secretKey) {


        Algorithm algorithm = Algorithm.HMAC256(secretKey);

        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plusSeconds(30 * 60); // 30 phút

        // Bắt đầu tạo token
        JWTCreator.Builder builder = JWT.create()
                .withSubject(decoded.getSubject())
                .withIssuer(decoded.getIssuer())
                .withAudience(decoded.getAudience().toArray(new String[0]));

        // Giữ lại các claim gốc nếu tồn tại
        if (decoded.getClaim("organization") != null && !decoded.getClaim("organization").isNull()) {
            builder.withClaim("organization", decoded.getClaim("organization").asString());
        }
        if (decoded.getClaim("tenant") != null && !decoded.getClaim("tenant").isNull()) {
            builder.withClaim("tenant", decoded.getClaim("tenant").asString());
        }
        if (decoded.getClaim("org_id") != null && !decoded.getClaim("org_id").isNull()) {
            builder.withClaim("org_id", decoded.getClaim("org_id").asString());
        }
        if (decoded.getClaim("org_name") != null && !decoded.getClaim("org_name").isNull()) {
            builder.withClaim("org_name", decoded.getClaim("org_name").asString());
        }
        if (decoded.getClaim("amr") != null && !decoded.getClaim("amr").isNull()) {
            builder.withClaim("amr", decoded.getClaim("amr").asList(String.class));
        }
        if (decoded.getClaim("sid") != null && !decoded.getClaim("sid").isNull()) {
            builder.withClaim("sid", decoded.getClaim("sid").asString());
        }

        // Thêm thông tin từ BearTokenLogin
        if (info.getUsers() != null && info.getUsers().getId() != null) {
            builder.withClaim("userId", info.getUsers().getId());
        }
        if (info.getRoles() != null) {
            builder.withClaim("roles", info.getRoles());
        }
        if (info.getAddress() != null) {
            builder.withClaim("address", info.getAddress());
        }
        if (info.getTokenExpireTime() != null) {
            builder.withClaim("tokenExpireTime", info.getTokenExpireTime().toString());
        }

        // Thời gian token
        builder.withIssuedAt(Date.from(issuedAt));
        builder.withExpiresAt(Date.from(expiresAt));

        return builder.sign(algorithm);
    }

}

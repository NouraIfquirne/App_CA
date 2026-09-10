package ma.damanecash.dashboard.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtil {

    private final SecretKey cleSecrete;
    private static final long DUREE_VALIDITE_MS = 8 * 60 * 60 * 1000;

    public JwtUtil(@Value("${jwt.secret}") String secretConfigure) {
        this.cleSecrete = Keys.hmacShaKeyFor(secretConfigure.getBytes(StandardCharsets.UTF_8));
    }

    public String genererToken(String nomUtilisateur) {
        Date maintenant = new Date();
        Date expiration = new Date(maintenant.getTime() + DUREE_VALIDITE_MS);
        return Jwts.builder()
                .subject(nomUtilisateur)
                .issuedAt(maintenant)
                .expiration(expiration)
                .signWith(cleSecrete)
                .compact();
    }

    public String extraireNomUtilisateur(String token) {
        return extraireClaim(token, Claims::getSubject);
    }

    public boolean estTokenValide(String token, String nomUtilisateurAttendu) {
        try {
            String nomUtilisateurDuToken = extraireNomUtilisateur(token);
            return nomUtilisateurDuToken.equals(nomUtilisateurAttendu) && !estExpire(token);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean estExpire(String token) {
        Date expiration = extraireClaim(token, Claims::getExpiration);
        return expiration.before(new Date());
    }

    private <T> T extraireClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser()
                .verifyWith(cleSecrete)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return resolver.apply(claims);
    }
}
package ma.damanecash.dashboard.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthFilter(JwtUtil jwtUtil, CustomUserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {

        String enTeteAuth = request.getHeader("Authorization");

        // Pas de token fourni, ou format incorrect -> on laisse passer la requête
        // sans authentifier ; Spring Security bloquera plus loin si l'endpoint
        // est protégé et qu'aucun utilisateur n'est authentifié.
        if (enTeteAuth == null || !enTeteAuth.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = enTeteAuth.substring(7); // retire "Bearer "
        String nomUtilisateur;

        try {
            nomUtilisateur = jwtUtil.extraireNomUtilisateur(token);
        } catch (Exception e) {
            // Token illisible/malformé -> on continue sans authentifier
            filterChain.doFilter(request, response);
            return;
        }

        // Si un nom d'utilisateur a été extrait et qu'aucune authentification
        // n'est encore posée pour cette requête, on vérifie le token
        if (nomUtilisateur != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(nomUtilisateur);

            if (jwtUtil.estTokenValide(token, userDetails.getUsername())) {
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}
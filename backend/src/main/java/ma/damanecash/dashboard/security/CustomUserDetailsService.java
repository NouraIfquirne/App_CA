package ma.damanecash.dashboard.security;

import ma.damanecash.dashboard.entity.Utilisateur;
import ma.damanecash.dashboard.repository.UtilisateurRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public CustomUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String nomUtilisateur) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurRepository
                .findByNomUtilisateurAndActifTrue(nomUtilisateur)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable ou inactif : " + nomUtilisateur));

        // Un seul rôle pour tous, conformément à ce qu'on a validé
        return new User(
                utilisateur.getNomUtilisateur(),
                utilisateur.getMotDePasse(),
                Collections.singletonList(() -> "ROLE_USER")
        );
    }
}
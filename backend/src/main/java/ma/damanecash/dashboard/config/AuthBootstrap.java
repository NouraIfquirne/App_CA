package ma.damanecash.dashboard.config;

import ma.damanecash.dashboard.entity.Utilisateur;
import ma.damanecash.dashboard.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Crée ou répare le compte admin par défaut.
 * Mot de passe initial : admin123
 */
@Component
public class AuthBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AuthBootstrap.class);
    private static final String NOM_ADMIN = "admin";
    private static final String MOT_DE_PASSE_ADMIN = "admin123";

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean syncDefaultAdmin;

    public AuthBootstrap(UtilisateurRepository utilisateurRepository,
                         PasswordEncoder passwordEncoder,
                         @Value("${app.auth.sync-default-admin:true}") boolean syncDefaultAdmin) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.syncDefaultAdmin = syncDefaultAdmin;
    }

    @Override
    public void run(ApplicationArguments args) {
        utilisateurRepository.findByNomUtilisateur(NOM_ADMIN).ifPresentOrElse(
                this::reparerAdminSiNecessaire,
                () -> {
                    if (utilisateurRepository.count() == 0) {
                        creerAdmin();
                    }
                }
        );
    }

    private void creerAdmin() {
        Utilisateur admin = new Utilisateur();
        admin.setNomUtilisateur(NOM_ADMIN);
        admin.setMotDePasse(passwordEncoder.encode(MOT_DE_PASSE_ADMIN));
        admin.setNomComplet("Administrateur");
        admin.setEmail("admin@damanecash.ma");
        admin.setActif(true);
        admin.setDateCreation(LocalDateTime.now());
        utilisateurRepository.save(admin);
        log.info("Compte '{}' créé (mot de passe : {}).", NOM_ADMIN, MOT_DE_PASSE_ADMIN);
    }

    private void reparerAdminSiNecessaire(Utilisateur admin) {
        boolean motDePasseInvalide = !passwordEncoder.matches(MOT_DE_PASSE_ADMIN, admin.getMotDePasse());
        boolean compteInactif = !Boolean.TRUE.equals(admin.getActif());

        if (!syncDefaultAdmin) {
            if (motDePasseInvalide) {
                log.warn("Le compte '{}' existe mais le mot de passe ne correspond pas à {}. "
                        + "Activez app.auth.sync-default-admin=true pour le réparer au démarrage.",
                        NOM_ADMIN, MOT_DE_PASSE_ADMIN);
            }
            return;
        }

        if (motDePasseInvalide || compteInactif) {
            admin.setMotDePasse(passwordEncoder.encode(MOT_DE_PASSE_ADMIN));
            admin.setActif(true);
            if (admin.getNomComplet() == null || admin.getNomComplet().isBlank()) {
                admin.setNomComplet("Administrateur");
            }
            utilisateurRepository.save(admin);
            log.info("Compte '{}' réparé (mot de passe : {}).", NOM_ADMIN, MOT_DE_PASSE_ADMIN);
        }
    }
}

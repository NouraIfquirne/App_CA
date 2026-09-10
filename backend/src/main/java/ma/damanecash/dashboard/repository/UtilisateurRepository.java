package ma.damanecash.dashboard.repository;

import ma.damanecash.dashboard.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByNomUtilisateur(String nomUtilisateur);

    Optional<Utilisateur> findByNomUtilisateurAndActifTrue(String nomUtilisateur);
}
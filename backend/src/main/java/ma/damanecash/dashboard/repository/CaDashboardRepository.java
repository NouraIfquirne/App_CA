package ma.damanecash.dashboard.repository;

import ma.damanecash.dashboard.entity.CaDashboard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * JpaSpecificationExecutor permet d'exécuter des Specifications
 * (requêtes construites dynamiquement) en plus des méthodes CRUD
 * standard de JpaRepository.
 */
public interface CaDashboardRepository
        extends JpaRepository<CaDashboard, String>, JpaSpecificationExecutor<CaDashboard> {
}
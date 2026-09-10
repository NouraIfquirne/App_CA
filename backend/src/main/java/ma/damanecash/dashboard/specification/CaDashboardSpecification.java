package ma.damanecash.dashboard.specification;
import ma.damanecash.dashboard.entity.CaDashboard;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;


public class CaDashboardSpecification {

    public static Specification<CaDashboard> avecFiltres(
            Integer annee,
            Integer mois,
            Integer jour,
            String shopId,
            String region,
            String typeAgence,
            String produit,
            String productType,
            String companyName 
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (annee != null) {
                predicates.add(cb.equal(root.get("annee"), annee));
            }
            if (mois != null) {
                predicates.add(cb.equal(root.get("mois"), mois));
            }
            if (jour != null) {
                predicates.add(cb.equal(root.get("jour"), jour));
            }
            if (shopId != null && !shopId.isBlank()) {
                predicates.add(cb.equal(root.get("shopId"), shopId));
            }
            if (region != null && !region.isBlank()) {
                predicates.add(cb.equal(root.get("region"), region));
            }
            if (typeAgence != null && !typeAgence.isBlank()) {
                predicates.add(cb.equal(root.get("typeAgence"), typeAgence));
            }
            if (produit != null && !produit.isBlank()) {
                predicates.add(cb.equal(root.get("produit"), produit));
            }
            if (productType != null && !productType.isBlank()) {
                predicates.add(cb.equal(root.get("productType"), productType));
            }
           if (companyName != null && !companyName.isBlank()) predicates.add(cb.equal(root.get("companyName"), companyName));


            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
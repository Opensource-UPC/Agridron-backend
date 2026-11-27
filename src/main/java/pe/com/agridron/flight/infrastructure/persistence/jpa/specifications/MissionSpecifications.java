package pe.com.agridron.flight.infrastructure.persistence.jpa.specifications;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import pe.com.agridron.flight.domain.model.queries.MissionSearchCriteria;
import pe.com.agridron.flight.infrastructure.persistence.jpa.entities.MissionPersistenceEntity;

import java.util.ArrayList;

/**
 * JPA Specification factory for mission search criteria.
 */
public final class MissionSpecifications {

    private MissionSpecifications() {
    }

    /**
     * Builds a {@link Specification} from the given search criteria.
     *
     * @param criteria the search filters
     * @return a Specification combining all non-null filters with AND
     */
    public static Specification<MissionPersistenceEntity> withCriteria(MissionSearchCriteria criteria) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();

            if (criteria.parcelId() != null) {
                predicates.add(cb.equal(root.get("parcelId"), criteria.parcelId()));
            }
            if (criteria.droneId() != null) {
                predicates.add(cb.equal(root.get("droneId"), criteria.droneId()));
            }
            if (criteria.status() != null) {
                predicates.add(cb.equal(root.get("status"), criteria.status()));
            }
            if (criteria.fromDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("scheduledAt"), criteria.fromDate()));
            }
            if (criteria.toDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("scheduledAt"), criteria.toDate()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

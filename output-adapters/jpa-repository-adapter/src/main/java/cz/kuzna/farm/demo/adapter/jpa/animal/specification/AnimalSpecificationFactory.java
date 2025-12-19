package cz.kuzna.farm.demo.adapter.jpa.animal.specification;

import cz.kuzna.farm.demo.adapter.jpa.animal.entity.AnimalEntity;
import cz.kuzna.farm.demo.core.animal.domain.AnimalFilter;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class AnimalSpecificationFactory {

    public Specification<AnimalEntity> create(AnimalFilter animalFilter) {

        return (root, query, criteriaBuilder) -> {

            var predicates = new ArrayList<Predicate>();

            if (animalFilter.getName() != null) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + animalFilter.getName().toLowerCase() + "%"));
            }

            if (animalFilter.getSpecies() != null) {
                predicates.add(criteriaBuilder.equal(root.get("species"), animalFilter.getSpecies().name()));
            }

            if (animalFilter.getMinAge() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("age"), animalFilter.getMinAge()));
            }

            if (animalFilter.getMaxAge() != null) {
                predicates.add(criteriaBuilder.lessThan(root.get("age"), animalFilter.getMaxAge()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));

        };
    }

}

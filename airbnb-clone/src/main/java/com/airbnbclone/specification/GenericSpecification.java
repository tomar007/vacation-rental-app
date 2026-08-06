package com.airbnbclone.specification;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
Spring Data JPA Specifications allow us to dynamically build queries using the Criteria API.
We will create a generic search specification that can be used for multiple entities.
*/
public class GenericSpecification<T> implements Specification<T> {
    private final Map<String, Object> filters;

    public GenericSpecification(Map<String, Object> filters) {
        this.filters = filters;
    }

    @Override
    public Predicate toPredicate(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
        List<Predicate> predicates = new ArrayList<>();

        if(filters != null && !filters.isEmpty()){
            filters.forEach((key,value) -> {
                if(value != null){
                    if( value instanceof String){
                        predicates.add(
                                criteriaBuilder.like(
                                        criteriaBuilder.lower(root.get(key)), "%" + value.toString().toLowerCase() + "%"
                                ));
                    } else {
                        predicates.add(criteriaBuilder.equal(root.get(key), value));
                    }
                }
            });
        }

        return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
    }
}

package com.airbnbclone.repository;

import com.airbnbclone.model.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface PropertyRepository extends JpaRepository<Property, Long>, JpaSpecificationExecutor<Property> {

    // Simple search - good enough for Phase 1. In Phase 3 you'll likely
    // replace/extend this with JPA Specifications for combined filters
    // (city + price range + date availability all at once).
    List<Property> findByCityIgnoreCase(String city);
}

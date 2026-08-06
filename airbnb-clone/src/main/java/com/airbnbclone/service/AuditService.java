package com.airbnbclone.service;

import com.airbnbclone.dto.PropertyHistoryResponse;
import com.airbnbclone.dto.PropertyResponse;
import com.airbnbclone.model.CustomRevisionEntity;
import com.airbnbclone.model.Property;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditService {

  @PersistenceContext private EntityManager entityManager;

  public List<PropertyHistoryResponse> getPropertyHistory(Long propertyId) {
    AuditReader auditReader = AuditReaderFactory.get(entityManager);

    List<Object[]> resultList =
        auditReader
            .createQuery()
            .forRevisionsOfEntity(Property.class, false, true)
            .add(AuditEntity.id().eq(propertyId))
            .addOrder(AuditEntity.revisionNumber().desc())
            .getResultList();

    List<PropertyHistoryResponse> historyResponses = new ArrayList<>();
    for (Object[] object : resultList) {
      Property property = (Property) object[0];
      CustomRevisionEntity revisionEntity = (CustomRevisionEntity) object[1];
      RevisionType revType = (RevisionType) object[2];

      if (revType == RevisionType.DEL) {
        // On a delete, Envers only populates the id - every other
        // field on `property` is null.
        historyResponses.add(
            PropertyHistoryResponse.from(
                revisionEntity.getId(),
                revType,
                property.getId(),
                null, // title
                null, // description
                null, // city
                null, // country
                null, // pricePerNight
                null, // maxGuests
                revisionEntity.getChangedByUser()));
        continue;
      }

      historyResponses.add(
          PropertyHistoryResponse.from(
              revisionEntity.getId(),
              revType,
              property.getId(),
              property.getTitle(),
              property.getDescription(),
              property.getCity(),
              property.getCountry(),
              property.getPricePerNight(),
              property.getMaxGuests(),
              revisionEntity.getChangedByUser()));
    }

    return historyResponses;
  }
}

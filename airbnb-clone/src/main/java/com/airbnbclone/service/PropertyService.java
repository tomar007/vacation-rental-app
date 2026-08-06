package com.airbnbclone.service;

import com.airbnbclone.dto.PaginationRequest;
import com.airbnbclone.dto.PaginationResponse;
import com.airbnbclone.dto.PropertyRequest;
import com.airbnbclone.dto.PropertyResponse;
import com.airbnbclone.exception.ResourceNotFoundException;
import com.airbnbclone.exception.UnauthorizedActionException;
import com.airbnbclone.model.Property;
import com.airbnbclone.model.Role;
import com.airbnbclone.model.User;
import com.airbnbclone.repository.PropertyRepository;
import com.airbnbclone.repository.UserRepository;
import com.airbnbclone.specification.GenericSpecification;
import com.airbnbclone.utils.PaginationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyService {

  private final PropertyRepository propertyRepository;
  private final UserRepository userRepository;

  public PropertyResponse createProperty(PropertyRequest request) {
    User host =
        userRepository
            .findById(request.hostId())
            .orElseThrow(
                () -> new ResourceNotFoundException("Host not found: " + request.hostId()));

    Property property = new Property();
    property.setTitle(request.title());
    property.setDescription(request.description());
    property.setCity(request.city());
    property.setCountry(request.country());
    property.setPricePerNight(request.pricePerNight());
    property.setMaxGuests(request.maxGuests());
    property.setHost(host);

    Property saved = propertyRepository.save(property);
    return PropertyResponse.from(saved);
  }

  // "properties" is the cache namespace. The key will automatically be "properties::[id]"
  @Cacheable(value = "properties", key = "#id")
  public PropertyResponse getProperty(Long id) {
    // This database call runs ONLY if the data is missing from Redis
    Property property =
        propertyRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Property not found: " + id));
    return PropertyResponse.from(property);
  }

  public PaginationResponse<PropertyResponse> getAllProperties(
      Map<String, Object> filters, PaginationRequest paginationRequest) {
    Pageable pageable = PaginationUtils.getPageable(paginationRequest);
    Page<Property> propertyPage =
        propertyRepository.findAll(new GenericSpecification<>(filters), pageable);

    List<PropertyResponse> propertyResponses =
        propertyPage.stream().map(PropertyResponse::from).toList();

    return PaginationUtils.getPaginatedResponse(
        propertyResponses,
        propertyPage.getTotalPages(),
        propertyPage.getTotalElements(),
        propertyPage.getSize(),
        propertyPage.getNumber(),
        propertyPage.isEmpty());
  }

  // Removes "properties::[id]" from Redis the moment this method completes
  @CacheEvict(value = "properties", key = "#id", beforeInvocation = true)
  @Transactional
  public void deleteProperty(Long id) {
    Property property =
            propertyRepository
                    .findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Property not found: " + id));

    User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    if(!currentUser.getRoles().contains(Role.ADMIN) && !property.getHost().getId().equals(currentUser.getId())){
      throw new UnauthorizedActionException("Only the owner is allowed to delete the property");
    }

    log.info("Deleting property with id : " + id);
    propertyRepository.delete(property);
  }

  @CacheEvict(value = "properties", key = "#id")
  public PropertyResponse updateProperty(Long id, PropertyRequest request) {
    Property property =
        propertyRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Property not found: " + id));

    User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    if(!currentUser.getRoles().contains(Role.ADMIN) && !property.getHost().getId().equals(currentUser.getId())){
      throw new UnauthorizedActionException("Only the owner is allowed to update the property");
    }

    property.setTitle(request.title());
    property.setDescription(
        request.description().isBlank() ? property.getDescription() : request.description());
    property.setCity(request.city());
    property.setCountry(request.country());
    property.setPricePerNight(request.pricePerNight());
    property.setMaxGuests(
        Objects.isNull(request.maxGuests()) ? property.getMaxGuests() : request.maxGuests());
    property.setUpdatedAt(LocalDateTime.now());

    return PropertyResponse.from(propertyRepository.save(property));
  }
}

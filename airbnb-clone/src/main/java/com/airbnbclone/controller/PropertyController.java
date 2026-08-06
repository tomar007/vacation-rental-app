package com.airbnbclone.controller;

import com.airbnbclone.dto.PaginationRequest;
import com.airbnbclone.dto.PaginationResponse;
import com.airbnbclone.dto.PropertyRequest;
import com.airbnbclone.dto.PropertyResponse;
import com.airbnbclone.service.PropertyService;
import com.airbnbclone.utils.PaginationUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/properties")
@RequiredArgsConstructor
public class PropertyController {

    private final PropertyService propertyService;

    @PreAuthorize("hasAnyRole('ADMIN','HOST')")
    @PostMapping
    public ResponseEntity<PropertyResponse> createProperty(@Valid @RequestBody PropertyRequest request) {
        PropertyResponse created = propertyService.createProperty(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public PropertyResponse getProperty(@PathVariable Long id) {
        return propertyService.getProperty(id);
    }

    @GetMapping
    public PaginationResponse<PropertyResponse> getAllProperties(
            @RequestParam(required = false) Integer pageNumber,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) Sort.Direction direction,
            @RequestBody Map<String, Object> filters) {
        PaginationRequest paginationRequest = PaginationUtils.getPaginatedRequest(pageNumber, size, sortField, direction);
        return propertyService.getAllProperties(filters, paginationRequest);
    }

    @PreAuthorize("hasAnyRole('ADMIN','HOST')")
    @PutMapping("/{id}")
    public ResponseEntity<PropertyResponse> updateProperty(@PathVariable Long id, @Valid @RequestBody PropertyRequest request) {
        PropertyResponse updatedPropertyResponse = propertyService.updateProperty(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(updatedPropertyResponse);
    }

    @PreAuthorize("hasAnyRole('ADMIN','HOST')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProperty(@PathVariable Long id) {
        propertyService.deleteProperty(id);
        return ResponseEntity.noContent().build();
    }
}

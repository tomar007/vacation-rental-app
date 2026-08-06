package com.airbnbclone.controller;

import com.airbnbclone.dto.UserRequest;
import com.airbnbclone.dto.PaginationRequest;
import com.airbnbclone.dto.PaginationResponse;
import com.airbnbclone.dto.UserResponse;
import com.airbnbclone.service.UserService;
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
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest request) {
        UserResponse created = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable Long id) {
        return userService.getUser(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public PaginationResponse<UserResponse> getAllUsers(
            @RequestParam(required = false) Integer pageNumber,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) Sort.Direction direction,
            @RequestBody Map<String, Object> filters) {
        PaginationRequest paginationRequest = PaginationUtils.getPaginatedRequest(pageNumber,size,sortField, direction);
        return userService.getAllUsers(filters, paginationRequest);
    }
}

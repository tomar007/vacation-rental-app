package com.airbnbclone.service;

import com.airbnbclone.dto.UserRequest;
import com.airbnbclone.dto.PaginationRequest;
import com.airbnbclone.dto.PaginationResponse;
import com.airbnbclone.dto.UserResponse;
import com.airbnbclone.exception.ResourceNotFoundException;
import com.airbnbclone.model.User;
import com.airbnbclone.repository.UserRepository;
import com.airbnbclone.specification.GenericSpecification;
import com.airbnbclone.utils.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * The "service" layer holds business logic. Controllers should stay thin (just handle HTTP
 * concerns); repositories should stay dumb (just talk to the DB). Logic like "reject duplicate
 * emails" belongs here in the middle.
 */
@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public UserResponse createUser(UserRequest request) {
    if (userRepository.existsByEmail(request.email())) {
      throw new IllegalArgumentException("Email already registered: " + request.email());
    }

    User user = new User();
    user.setFullName(request.fullName());
    user.setEmail(request.email());
    user.setPassword(passwordEncoder.encode(request.password()));
    user.getRoles().addAll(request.roles());

    User saved = userRepository.save(user);
    return UserResponse.from(saved);
  }

  public UserResponse getUser(Long id) {
    User user =
        userRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    return UserResponse.from(user);
  }

  public PaginationResponse<UserResponse> getAllUsers(
      Map<String, Object> filters, PaginationRequest paginationRequest) {
    Pageable pageable = PaginationUtils.getPageable(paginationRequest);

    Page<User> users = userRepository.findAll(new GenericSpecification<>(filters), pageable);

    List<UserResponse> userResponses = users.stream().map(UserResponse::from).toList();

    return PaginationUtils.getPaginatedResponse(
        userResponses,
        users.getTotalPages(),
        users.getTotalElements(),
        users.getSize(),
        users.getNumber(),
        users.isEmpty());
  }
}

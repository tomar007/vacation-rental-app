package com.airbnbclone.utils;

import com.airbnbclone.dto.PaginationRequest;
import com.airbnbclone.dto.PaginationResponse;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PaginationUtils {

    public static Pageable getPageable(PaginationRequest paginationRequest) {
        return org.springframework.data.domain.PageRequest.of(
                paginationRequest.getPageNumber(),
                paginationRequest.getSize(),
                paginationRequest.getDirection(),
                paginationRequest.getSortField());
    }

    public static PaginationRequest getPaginatedRequest(Integer pageNumber,
                                                        Integer size,
                                                        String sortField,
                                                        Sort.Direction direction) {
        return new PaginationRequest(pageNumber, size, sortField, direction);
    }


    public static <T> PaginationResponse<T> getPaginatedResponse(
            Collection<T> content,
            Integer totalPages,
            long totalElements,
            Integer size,
            Integer pageNumber,
            boolean empty) {
        return new PaginationResponse<T>(
                content,
                totalPages,
                totalElements,
                size,
                pageNumber,
                empty);
    }

}

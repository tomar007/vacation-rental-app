package com.airbnbclone.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collection;

/**
 * The PagingResult<T> class is a generic data structure designed to represent paginated results.
 * It contains a collection of items (content) of type T, along with pagination metadata:
 * totalPages (the total number of pages),
 * totalElements (the total count of elements across all pages),
 * size (the size of each page),
 * pageNumber (the current page number, incremented by 1 as we want our page index to start from 1),
 * and empty (a boolean indicating if the result set is empty).
 */

@Data
@NoArgsConstructor
public class PaginationResponse<T>  {
    private Collection<T> content;
    private Integer totalPages;
    private long totalElements;
    private Integer size;
    private Integer pageNumber;
    private boolean empty;

    public PaginationResponse(Collection<T> content, Integer totalPages, long totalElements, Integer size, Integer pageNumber, boolean empty) {
        this.content = content;
        this.totalPages = totalPages;
        this.totalElements = totalElements;
        this.size = size;
        this.pageNumber = pageNumber + 1;
        this.empty = empty;
    }
}

package com.jira.jiraclone.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagedResponse<T> {

    private List<T> content;

    private int page;           // current page (0-based)
    private int size;           // page size requested
    private long totalElements; // total records across all pages
    private int totalPages;     // total number of pages
    private boolean first;      // is this the first page?
    private boolean last;       // is this the last page?

    /**
     * Convenience factory — build a PagedResponse directly from a Spring Page.
     */
    public static <T> PagedResponse<T> of(Page<T> pageResult) {
        return PagedResponse.<T>builder()
                .content(pageResult.getContent())
                .page(pageResult.getNumber())
                .size(pageResult.getSize())
                .totalElements(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .first(pageResult.isFirst())
                .last(pageResult.isLast())
                .build();
    }
}
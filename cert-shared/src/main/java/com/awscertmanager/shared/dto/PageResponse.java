package com.awscertmanager.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class PageResponse<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean last;

    public static <T> PageResponse<T> of(List<T> content, int page, int size, long totalElements, int totalPages, boolean last) {
        return new PageResponse<>(content, page, size, totalElements, totalPages, last);
    }
}

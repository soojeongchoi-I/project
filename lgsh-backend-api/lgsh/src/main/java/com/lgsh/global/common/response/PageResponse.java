package com.lgsh.global.common.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageResponse<T> {
    private List<T> content;
    private long totalCount;
    private int page;
    private int size;
    private int totalPages;
    private boolean hasNext;

    public static <T> PageResponse<T> of(List<T> content, Number totalCount, int page, int size) {
        long total = totalCount != null ? totalCount.longValue() : 0;
        int totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;
        boolean hasNext = page < totalPages;

        return PageResponse.<T>builder()
                .content(content)
                .totalCount(total)
                .page(page)
                .size(size)
                .totalPages(totalPages)
                .hasNext(hasNext)
                .build();
    }
}

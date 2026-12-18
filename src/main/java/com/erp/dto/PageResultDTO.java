package com.erp.dto;

import java.util.Collections;
import java.util.List;

public class PageResultDTO<T> {

    private final List<T> content;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;

    public PageResultDTO(List<T> content, int page, int size, long totalElements) {
        this.content = content != null ? content : Collections.emptyList();
        this.size = Math.max(1, size);
        this.totalElements = Math.max(0L, totalElements);
        this.totalPages = this.totalElements == 0
                ? 0
                : (int) Math.ceil((double) this.totalElements / this.size);
        this.page = this.totalPages == 0
                ? 1
                : Math.min(Math.max(1, page), this.totalPages);
    }

    public List<T> getContent() {
        return content;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isHasPrevious() {
        return page > 1 && totalPages > 0;
    }

    public boolean isHasNext() {
        return page < totalPages;
    }

    public long getStartRecord() {
        if (totalElements == 0) {
            return 0;
        }
        return (long) (page - 1) * size + 1;
    }

    public long getEndRecord() {
        if (totalElements == 0) {
            return 0;
        }
        return Math.min((long) page * size, totalElements);
    }
}

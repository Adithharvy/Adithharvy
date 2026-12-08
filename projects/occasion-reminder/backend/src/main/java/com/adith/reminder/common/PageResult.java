package com.adith.reminder.common;
import java.util.List;
public record PageResult<T>(List<T> items, int page, int size, long totalElements, int totalPages) {
    public static <T> PageResult<T> of(List<T> items, int page, int size, long count) {
        return new PageResult<>(items, page, size, count, (int) Math.ceil((double) count / size));
    }
}

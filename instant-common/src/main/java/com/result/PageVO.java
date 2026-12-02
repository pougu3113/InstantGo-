package com.result;

import java.util.List;
import java.util.Objects;

/** 通用分页结果，不依赖 MyBatis-Plus 的 IPage。页码从 1 开始。 */
public final class PageVO<T> {
    private final List<T> records;
    private final long total;
    private final long page;
    private final long size;
    private final long pages;

    public PageVO(List<T> records, long total, long page, long size) {
        if (total < 0 || page < 1 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid pagination: total >= 0, page >= 1, 1 <= size <= 100");
        }
        this.records = List.copyOf(Objects.requireNonNull(records, "records"));
        if (this.records.size() > size || this.records.size() > total) {
            throw new IllegalArgumentException("Record count exceeds page size or total");
        }
        this.total = total;
        this.page = page;
        this.size = size;
        this.pages = total / size + (total % size == 0 ? 0 : 1);
    }

    public static <T> PageVO<T> of(List<T> records, long total, long page, long size) {
        return new PageVO<>(records, total, page, size);
    }

    public List<T> getRecords() { return records; }
    public long getTotal() { return total; }
    public long getPage() { return page; }
    public long getSize() { return size; }
    public long getPages() { return pages; }
}

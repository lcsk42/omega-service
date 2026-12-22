package com.lcsk42.biz.admin.util;

import com.lcsk42.frameworks.starter.convention.model.query.PageQuery;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PageUtils {

    private static final long DEFAULT_PAGE_SIZE = 10L;
    private static final long MAX_PAGE_SIZE = 100L;

    public static long current(PageQuery pageQuery) {
        Long current = pageQuery == null ? null : pageQuery.getCurrent();
        return current == null || current < 1 ? 1L : current;
    }

    public static long size(PageQuery pageQuery) {
        Long size = pageQuery == null ? null : pageQuery.getSize();
        return size == null || size < 1 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
    }
}

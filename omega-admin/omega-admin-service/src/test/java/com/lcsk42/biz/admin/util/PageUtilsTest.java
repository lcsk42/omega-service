package com.lcsk42.biz.admin.util;

import com.lcsk42.frameworks.starter.convention.model.query.PageQuery;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PageUtilsTest {

    @Test
    void normalizesInvalidAndExcessivePageParams() {
        PageQuery nullQuery = new PageQuery();
        assertThat(PageUtils.current(nullQuery)).isEqualTo(1L);
        assertThat(PageUtils.size(nullQuery)).isEqualTo(10L);

        PageQuery negativeQuery = new PageQuery(-1L, 0L);
        assertThat(PageUtils.current(negativeQuery)).isEqualTo(1L);
        assertThat(PageUtils.size(negativeQuery)).isEqualTo(10L);

        PageQuery tooLargeQuery = new PageQuery(2L, 1000L);
        assertThat(PageUtils.current(tooLargeQuery)).isEqualTo(2L);
        assertThat(PageUtils.size(tooLargeQuery)).isEqualTo(100L);
    }
}

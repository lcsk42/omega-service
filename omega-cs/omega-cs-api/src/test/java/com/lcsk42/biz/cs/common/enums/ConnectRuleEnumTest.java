package com.lcsk42.biz.cs.common.enums;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class ConnectRuleEnumTest {

    @Test
    void enumValuesAreUnique() {
        long distinctValues = Arrays.stream(ConnectRuleEnum.values())
                .map(ConnectRuleEnum::getValue)
                .distinct()
                .count();
        assertThat(distinctValues).isEqualTo(ConnectRuleEnum.values().length);
    }
}

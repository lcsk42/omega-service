package com.lcsk42.biz.admin.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SystemUserStatusDTO {

    @NotNull
    @Schema(description = "是否禁用")
    private Boolean disabled;
}

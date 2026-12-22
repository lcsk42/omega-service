package com.lcsk42.biz.admin.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class SystemPermissionIdsDTO {

    @NotNull
    @Schema(description = "权限ID列表，空数组表示清空")
    private List<Long> permissionIds;
}

package com.lcsk42.biz.admin.model.dto;

import com.lcsk42.biz.admin.common.enums.PermissionTypeEnum;
import com.lcsk42.frameworks.starter.convention.model.query.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SystemPermissionDTO extends PageQuery {

    @Schema(description = "主键")
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Schema(description = "权限标识")
    private String permissionCode;

    @NotBlank
    @Size(max = 50)
    @Schema(description = "权限名称")
    private String permissionName;

    @Schema(description = "类型")
    private PermissionTypeEnum permissionType;

    @Schema(description = "关联菜单ID")
    private Long menuId;

    @Size(max = 10)
    @Schema(description = "HTTP方法")
    private String httpMethod;

    @Size(max = 255)
    @Schema(description = "接口路径")
    private String apiPath;

    @Schema(description = "显示顺序")
    private Integer sortOrder;
}

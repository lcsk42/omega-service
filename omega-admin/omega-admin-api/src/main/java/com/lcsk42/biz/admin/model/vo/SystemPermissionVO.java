package com.lcsk42.biz.admin.model.vo;

import com.lcsk42.biz.admin.common.enums.PermissionTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class SystemPermissionVO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "权限标识")
    private String permissionCode;

    @Schema(description = "权限名称")
    private String permissionName;

    @Schema(description = "类型")
    private PermissionTypeEnum permissionType;

    @Schema(description = "关联菜单ID")
    private Long menuId;

    @Schema(description = "HTTP方法")
    private String httpMethod;

    @Schema(description = "接口路径")
    private String apiPath;

    @Schema(description = "显示顺序")
    private Integer sortOrder;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

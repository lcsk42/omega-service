package com.lcsk42.biz.admin.model.dto;

import com.lcsk42.biz.admin.common.enums.DataScopeEnum;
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
public class SystemRoleDTO extends PageQuery {

    @Schema(description = "主键")
    private Long id;

    @NotBlank
    @Size(max = 50)
    @Schema(description = "角色编码")
    private String roleCode;

    @NotBlank
    @Size(max = 50)
    @Schema(description = "角色名称")
    private String roleName;

    @Schema(description = "数据范围")
    private DataScopeEnum dataScope;

    @Size(max = 255)
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "显示顺序")
    private Integer sortOrder;
}

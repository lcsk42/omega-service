package com.lcsk42.biz.admin.model.dto;

import com.lcsk42.biz.admin.common.enums.GenderEnum;
import com.lcsk42.frameworks.starter.convention.model.query.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SystemUserQueryDTO extends PageQuery {

    @Schema(description = "组织ID")
    private Long orgId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "用户性别")
    private GenderEnum gender;

    @Schema(description = "是否禁用")
    private Boolean disabled;
}

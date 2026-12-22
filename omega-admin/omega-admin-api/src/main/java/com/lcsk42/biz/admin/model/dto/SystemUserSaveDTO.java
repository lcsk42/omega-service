package com.lcsk42.biz.admin.model.dto;

import com.lcsk42.biz.admin.common.enums.GenderEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SystemUserSaveDTO {

    @Schema(description = "主键（更新时必填）")
    private Long id;

    @Schema(description = "组织ID")
    private Long orgId;

    @NotBlank
    @Size(max = 50)
    @Schema(description = "用户名")
    private String username;

    @Email
    @Size(max = 100)
    @Schema(description = "邮箱")
    private String email;

    @Size(max = 20)
    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "用户性别")
    private GenderEnum gender;

    @Size(max = 255)
    @Schema(description = "头像")
    private String avatar;

    @Size(min = 8, max = 255)
    @Schema(description = "密码（创建时必填，更新时留空表示不修改）")
    private String password;

    @Schema(description = "是否系统内置用户")
    private Boolean internal;

    @Schema(description = "是否禁用")
    private Boolean disabled;
}

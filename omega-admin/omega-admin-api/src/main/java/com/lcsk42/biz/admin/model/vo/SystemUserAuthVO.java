package com.lcsk42.biz.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 内部认证用用户信息，包含密码哈希和盐值，只能通过内部接口提供给认证服务，禁止直接暴露给公网。
 */
@Getter
@Setter
@NoArgsConstructor
@FieldNameConstants
public class SystemUserAuthVO {
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "组织ID")
    private Long orgId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "密码")
    private String password;

    @Schema(description = "密码盐值")
    private String salt;

    @Schema(description = "是否系统内置用户")
    private Boolean internal;

    @Schema(description = "是否禁用")
    private Boolean disabled;

    @Schema(description = "是否删除")
    private Boolean deleted;

    @Schema(description = "密码最后更新时间")
    private LocalDateTime lastPasswordUpdateTime;

    @Schema(description = "角色编码列表")
    private List<String> roleCodes;

    @Schema(description = "权限标识列表")
    private List<String> permissionCodes;
}

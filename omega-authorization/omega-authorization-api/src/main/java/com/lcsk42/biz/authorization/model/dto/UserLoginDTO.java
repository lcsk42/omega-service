package com.lcsk42.biz.authorization.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "用户 Login 参数")
public class UserLoginDTO {
    /**
     * 用户名
     */
    @NotBlank
    @Size(max = 255)
    @Schema(description = "用户名")
    private String usernameOrEmailOrMobile;

    /**
     * 密码
     */
    @NotBlank
    @Size(max = 255)
    @Schema(description = "密码")
    private String password;
}

package com.lcsk42.biz.admin.model.dto;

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
public class SystemUserRegisterDTO {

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

    @NotBlank
    @Size(min = 8, max = 255)
    @Schema(description = "密码")
    private String password;
}

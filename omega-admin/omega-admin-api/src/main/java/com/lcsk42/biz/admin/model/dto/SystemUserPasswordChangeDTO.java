package com.lcsk42.biz.admin.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SystemUserPasswordChangeDTO {

    @NotBlank
    @Schema(description = "当前密码")
    private String oldPassword;

    @NotBlank
    @Size(min = 8, max = 255)
    @Schema(description = "新密码")
    private String newPassword;
}

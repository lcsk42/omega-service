package com.lcsk42.biz.cs.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Tag(name = "ChatRecordDTO", description = "留言")
public class ChatRecordDTO {
    @Size(max = 50)
    @Schema(description = "用户名")
    private String username;

    @Size(max = 20)
    @Schema(description = "手机号")
    private String mobile;

    @Email
    @Size(max = 100)
    @Schema(description = "邮箱")
    private String email;

    @NotBlank
    @Size(max = 5000)
    @Schema(description = "留言内容")
    private String content;
}

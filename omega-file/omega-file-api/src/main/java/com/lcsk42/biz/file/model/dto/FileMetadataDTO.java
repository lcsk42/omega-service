package com.lcsk42.biz.file.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class FileMetadataDTO {
    @NotNull
    @Schema(description = "主键ID")
    private Long id;

    @Size(max = 255)
    @Schema(description = "文件名称")
    private String name;

    @PositiveOrZero
    @Schema(description = "文件大小（字节）")
    private Long size;
}

package com.lcsk42.biz.file.model.dto;

import com.lcsk42.frameworks.starter.convention.model.query.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class FileQueryDTO extends PageQuery {

    @Schema(description = "文件ID")
    private Long id;

    @Schema(description = "批次ID")
    private String batchId;
}

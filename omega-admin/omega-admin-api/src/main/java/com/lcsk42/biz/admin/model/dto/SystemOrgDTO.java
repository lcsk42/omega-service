package com.lcsk42.biz.admin.model.dto;

import com.lcsk42.frameworks.starter.convention.model.query.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SystemOrgDTO extends PageQuery {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "父组织ID，0 表示顶级组织")
    private Long parentId;

    @NotNull
    @Schema(description = "编码")
    private Long orgCode;

    @NotBlank
    @Size(max = 50)
    @Schema(description = "名称")
    private String orgName;

    @Size(max = 50)
    @Schema(description = "名称英文")
    private String orgNameEnglish;

    @Size(max = 30)
    @Schema(description = "简称")
    private String orgAbbreviation;

    @Size(max = 30)
    @Schema(description = "简称英文")
    private String orgLetterCode;

    @Schema(description = "显示顺序")
    private Integer sortOrder;
}

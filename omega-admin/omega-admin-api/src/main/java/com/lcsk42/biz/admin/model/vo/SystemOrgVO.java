package com.lcsk42.biz.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class SystemOrgVO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "父组织ID")
    private Long parentId;

    @Schema(description = "编码")
    private Long orgCode;

    @Schema(description = "名称")
    private String orgName;

    @Schema(description = "名称英文")
    private String orgNameEnglish;

    @Schema(description = "简称")
    private String orgAbbreviation;

    @Schema(description = "简称英文")
    private String orgLetterCode;

    @Schema(description = "显示顺序")
    private Integer sortOrder;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "子组织列表（仅树接口返回）")
    private List<SystemOrgVO> children;
}

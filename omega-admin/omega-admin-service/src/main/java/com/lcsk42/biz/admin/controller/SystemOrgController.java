package com.lcsk42.biz.admin.controller;

import com.lcsk42.biz.admin.common.exception.AdminErrorCode;
import com.lcsk42.biz.admin.model.convert.SystemOrgConverter;
import com.lcsk42.biz.admin.model.dto.SystemOrgDTO;
import com.lcsk42.biz.admin.model.po.SystemOrgPO;
import com.lcsk42.biz.admin.model.vo.SystemOrgVO;
import com.lcsk42.biz.admin.service.SystemOrgService;
import com.lcsk42.frameworks.starter.convention.model.response.PageResult;
import com.lcsk42.frameworks.starter.database.mybatisplus.model.page.PageResults;
import com.lcsk42.frameworks.starter.log.core.annotation.Log;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/org")
@RequiredArgsConstructor
@Tag(description = "组织管理", name = "组织管理")
public class SystemOrgController {

    private final SystemOrgService systemOrgService;

    @GetMapping("/page")
    @Operation(summary = "查询组织列表", description = "根据条件分页查询组织")
    public PageResult<SystemOrgVO> page(
            @ModelAttribute @ParameterObject SystemOrgDTO systemOrgDTO) {
        return PageResults.of(systemOrgService.page(systemOrgDTO),
                SystemOrgConverter.INSTANCE::toV);
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询组织详情", description = "根据 ID 查询组织")
    public SystemOrgVO get(@PathVariable Long id) {
        SystemOrgPO systemOrgPO = systemOrgService.getById(id);
        if (systemOrgPO == null) {
            throw AdminErrorCode.ORG_NOT_FOUND.toException();
        }
        systemOrgService.assertOrgAccessible(id);
        return SystemOrgConverter.INSTANCE.toV(systemOrgPO);
    }

    @Log
    @PostMapping
    @Operation(summary = "新增组织", description = "新增组织信息")
    public SystemOrgVO create(@Valid @RequestBody SystemOrgDTO systemOrgDTO) {
        return SystemOrgConverter.INSTANCE.toV(systemOrgService.create(
                SystemOrgConverter.INSTANCE.toP(systemOrgDTO)));
    }

    @Log
    @PutMapping
    @Operation(summary = "修改组织", description = "修改组织信息")
    public SystemOrgVO update(@Valid @RequestBody SystemOrgDTO systemOrgDTO) {
        return SystemOrgConverter.INSTANCE.toV(systemOrgService.update(
                SystemOrgConverter.INSTANCE.toP(systemOrgDTO)));
    }

    @Log
    @DeleteMapping("/{id}")
    @Operation(summary = "删除组织", description = "根据 ID 删除组织")
    public Boolean delete(@PathVariable Long id) {
        return systemOrgService.delete(id);
    }
}

package com.lcsk42.biz.admin.controller;

import com.lcsk42.biz.admin.common.exception.AdminErrorCode;
import com.lcsk42.biz.admin.model.convert.SystemRoleConverter;
import com.lcsk42.biz.admin.model.dto.SystemRoleDTO;
import com.lcsk42.biz.admin.model.po.SystemRolePO;
import com.lcsk42.biz.admin.model.vo.SystemRoleVO;
import com.lcsk42.biz.admin.service.SystemRoleService;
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
@RequestMapping("/role")
@RequiredArgsConstructor
@Tag(description = "角色管理", name = "角色管理")
public class SystemRoleController {

    private final SystemRoleService systemRoleService;

    @GetMapping("/page")
    @Operation(summary = "查询角色列表", description = "根据条件分页查询角色")
    public PageResult<SystemRoleVO> page(
            @ModelAttribute @ParameterObject SystemRoleDTO systemRoleDTO) {
        return PageResults.of(systemRoleService.page(systemRoleDTO),
                SystemRoleConverter.INSTANCE::toV);
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询角色详情", description = "根据 ID 查询角色")
    public SystemRoleVO get(@PathVariable Long id) {
        SystemRolePO systemRolePO = systemRoleService.getById(id);
        if (systemRolePO == null) {
            throw AdminErrorCode.ROLE_NOT_FOUND.toException();
        }
        return SystemRoleConverter.INSTANCE.toV(systemRolePO);
    }

    @Log
    @PostMapping
    @Operation(summary = "新增角色", description = "新增角色信息")
    public SystemRoleVO create(@Valid @RequestBody SystemRoleDTO systemRoleDTO) {
        return SystemRoleConverter.INSTANCE.toV(systemRoleService.create(
                SystemRoleConverter.INSTANCE.toP(systemRoleDTO)));
    }

    @Log
    @PutMapping
    @Operation(summary = "修改角色", description = "修改角色信息")
    public SystemRoleVO update(@Valid @RequestBody SystemRoleDTO systemRoleDTO) {
        return SystemRoleConverter.INSTANCE.toV(systemRoleService.update(
                SystemRoleConverter.INSTANCE.toP(systemRoleDTO)));
    }

    @Log
    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色", description = "根据 ID 删除角色")
    public Boolean delete(@PathVariable Long id) {
        return systemRoleService.delete(id);
    }
}

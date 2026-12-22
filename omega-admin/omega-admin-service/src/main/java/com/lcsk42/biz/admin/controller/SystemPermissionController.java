package com.lcsk42.biz.admin.controller;

import com.lcsk42.biz.admin.common.exception.AdminErrorCode;
import com.lcsk42.biz.admin.model.convert.SystemPermissionConverter;
import com.lcsk42.biz.admin.model.dto.SystemPermissionDTO;
import com.lcsk42.biz.admin.model.po.SystemPermissionPO;
import com.lcsk42.biz.admin.model.vo.SystemPermissionVO;
import com.lcsk42.biz.admin.service.SystemPermissionService;
import com.lcsk42.frameworks.starter.convention.model.response.PageResult;
import com.lcsk42.frameworks.starter.database.mybatisplus.model.page.PageResults;
import com.lcsk42.frameworks.starter.log.core.annotation.Log;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/permission")
@RequiredArgsConstructor
@Tag(description = "权限管理", name = "权限管理")
public class SystemPermissionController {

    private final SystemPermissionService systemPermissionService;

    @GetMapping("/page")
    @Operation(summary = "查询权限列表", description = "根据条件分页查询权限")
    @PreAuthorize("@permissionChecker.has('admin:permission:list')")
    public PageResult<SystemPermissionVO> page(
            @ModelAttribute @ParameterObject SystemPermissionDTO systemPermissionDTO) {
        return PageResults.of(systemPermissionService.page(systemPermissionDTO),
                SystemPermissionConverter.INSTANCE::toV);
    }

    @GetMapping("/all")
    @Operation(summary = "查询全部权限", description = "查询全部权限列表")
    @PreAuthorize("@permissionChecker.hasAny('admin:permission:list', 'admin:role:assign-permission')")
    public List<SystemPermissionVO> all() {
        return systemPermissionService.listAll().stream()
                .map(SystemPermissionConverter.INSTANCE::toV)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询权限详情", description = "根据 ID 查询权限")
    @PreAuthorize("@permissionChecker.has('admin:permission:list')")
    public SystemPermissionVO get(@PathVariable Long id) {
        SystemPermissionPO systemPermissionPO = systemPermissionService.getById(id);
        if (systemPermissionPO == null) {
            throw AdminErrorCode.PERMISSION_NOT_FOUND.toException();
        }
        return SystemPermissionConverter.INSTANCE.toV(systemPermissionPO);
    }

    @Log
    @PostMapping
    @Operation(summary = "新增权限", description = "新增权限信息")
    @PreAuthorize("@permissionChecker.has('admin:permission:create')")
    public SystemPermissionVO create(@Valid @RequestBody SystemPermissionDTO systemPermissionDTO) {
        return SystemPermissionConverter.INSTANCE.toV(systemPermissionService.create(
                SystemPermissionConverter.INSTANCE.toP(systemPermissionDTO)));
    }

    @Log
    @PutMapping
    @Operation(summary = "修改权限", description = "修改权限信息")
    @PreAuthorize("@permissionChecker.has('admin:permission:update')")
    public SystemPermissionVO update(@Valid @RequestBody SystemPermissionDTO systemPermissionDTO) {
        return SystemPermissionConverter.INSTANCE.toV(systemPermissionService.update(
                SystemPermissionConverter.INSTANCE.toP(systemPermissionDTO)));
    }

    @Log
    @DeleteMapping("/{id}")
    @Operation(summary = "删除权限", description = "根据 ID 删除权限")
    @PreAuthorize("@permissionChecker.has('admin:permission:delete')")
    public Boolean delete(@PathVariable Long id) {
        return systemPermissionService.delete(id);
    }
}

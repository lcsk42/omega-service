package com.lcsk42.biz.admin.controller;

import com.lcsk42.biz.admin.common.exception.AdminErrorCode;
import com.lcsk42.biz.admin.model.convert.SystemMenuConverter;
import com.lcsk42.biz.admin.model.convert.SystemOrgConverter;
import com.lcsk42.biz.admin.model.convert.SystemPermissionConverter;
import com.lcsk42.biz.admin.model.convert.SystemRoleConverter;
import com.lcsk42.biz.admin.model.dto.SystemMenuIdsDTO;
import com.lcsk42.biz.admin.model.dto.SystemOrgIdsDTO;
import com.lcsk42.biz.admin.model.dto.SystemPermissionIdsDTO;
import com.lcsk42.biz.admin.model.dto.SystemRoleDTO;
import com.lcsk42.biz.admin.model.po.SystemRolePO;
import com.lcsk42.biz.admin.model.vo.SystemMenuVO;
import com.lcsk42.biz.admin.model.vo.SystemOrgVO;
import com.lcsk42.biz.admin.model.vo.SystemPermissionVO;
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
@RequestMapping("/role")
@RequiredArgsConstructor
@Tag(description = "角色管理", name = "角色管理")
public class SystemRoleController {

    private final SystemRoleService systemRoleService;

    @GetMapping("/page")
    @Operation(summary = "查询角色列表", description = "根据条件分页查询角色")
    @PreAuthorize("@permissionChecker.has('admin:role:list')")
    public PageResult<SystemRoleVO> page(
            @ModelAttribute @ParameterObject SystemRoleDTO systemRoleDTO) {
        return PageResults.of(systemRoleService.page(systemRoleDTO),
                SystemRoleConverter.INSTANCE::toV);
    }

    @GetMapping("/all")
    @Operation(summary = "查询全部角色", description = "查询全部角色列表")
    @PreAuthorize("@permissionChecker.hasAny('admin:role:list', 'admin:user:assign-role')")
    public List<SystemRoleVO> all() {
        return systemRoleService.listAll().stream()
                .map(SystemRoleConverter.INSTANCE::toV)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询角色详情", description = "根据 ID 查询角色")
    @PreAuthorize("@permissionChecker.has('admin:role:list')")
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
    @PreAuthorize("@permissionChecker.has('admin:role:create')")
    public SystemRoleVO create(@Valid @RequestBody SystemRoleDTO systemRoleDTO) {
        return SystemRoleConverter.INSTANCE.toV(systemRoleService.create(
                SystemRoleConverter.INSTANCE.toP(systemRoleDTO)));
    }

    @Log
    @PutMapping
    @Operation(summary = "修改角色", description = "修改角色信息")
    @PreAuthorize("@permissionChecker.has('admin:role:update')")
    public SystemRoleVO update(@Valid @RequestBody SystemRoleDTO systemRoleDTO) {
        return SystemRoleConverter.INSTANCE.toV(systemRoleService.update(
                SystemRoleConverter.INSTANCE.toP(systemRoleDTO)));
    }

    @Log
    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色", description = "根据 ID 删除角色")
    @PreAuthorize("@permissionChecker.has('admin:role:delete')")
    public Boolean delete(@PathVariable Long id) {
        return systemRoleService.delete(id);
    }

    @GetMapping("/{id}/menus")
    @Operation(summary = "查询角色菜单", description = "查询角色已绑定菜单")
    @PreAuthorize("@permissionChecker.hasAny('admin:role:list', 'admin:role:assign-menu')")
    public List<SystemMenuVO> listMenus(@PathVariable Long id) {
        return systemRoleService.listMenus(id).stream()
                .map(SystemMenuConverter.INSTANCE::toT)
                .toList();
    }

    @Log
    @PutMapping("/{id}/menus")
    @Operation(summary = "绑定角色菜单", description = "全量替换角色绑定菜单")
    @PreAuthorize("@permissionChecker.has('admin:role:assign-menu')")
    public List<SystemMenuVO> assignMenus(@PathVariable Long id,
            @Valid @RequestBody SystemMenuIdsDTO systemMenuIdsDTO) {
        systemRoleService.assignMenus(id, systemMenuIdsDTO.getMenuIds());
        return listMenus(id);
    }

    @GetMapping("/{id}/permissions")
    @Operation(summary = "查询角色权限", description = "查询角色已绑定权限")
    @PreAuthorize("@permissionChecker.hasAny('admin:role:list', 'admin:role:assign-permission')")
    public List<SystemPermissionVO> listPermissions(@PathVariable Long id) {
        return systemRoleService.listPermissions(id).stream()
                .map(SystemPermissionConverter.INSTANCE::toV)
                .toList();
    }

    @Log
    @PutMapping("/{id}/permissions")
    @Operation(summary = "绑定角色权限", description = "全量替换角色绑定权限")
    @PreAuthorize("@permissionChecker.has('admin:role:assign-permission')")
    public List<SystemPermissionVO> assignPermissions(@PathVariable Long id,
            @Valid @RequestBody SystemPermissionIdsDTO systemPermissionIdsDTO) {
        systemRoleService.assignPermissions(id, systemPermissionIdsDTO.getPermissionIds());
        return listPermissions(id);
    }

    @GetMapping("/{id}/orgs")
    @Operation(summary = "查询角色自定义数据范围组织", description = "查询 CUSTOM 数据范围角色绑定的组织")
    @PreAuthorize("@permissionChecker.hasAny('admin:role:list', 'admin:role:assign-org')")
    public List<SystemOrgVO> listOrgs(@PathVariable Long id) {
        return systemRoleService.listOrgs(id).stream()
                .map(SystemOrgConverter.INSTANCE::toV)
                .toList();
    }

    @Log
    @PutMapping("/{id}/orgs")
    @Operation(summary = "绑定角色自定义数据范围组织", description = "全量替换角色自定义数据范围组织")
    @PreAuthorize("@permissionChecker.has('admin:role:assign-org')")
    public List<SystemOrgVO> assignOrgs(@PathVariable Long id,
            @Valid @RequestBody SystemOrgIdsDTO systemOrgIdsDTO) {
        systemRoleService.assignOrgs(id, systemOrgIdsDTO.getOrgIds());
        return listOrgs(id);
    }
}

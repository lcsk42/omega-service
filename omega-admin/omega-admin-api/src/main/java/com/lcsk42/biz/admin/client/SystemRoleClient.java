package com.lcsk42.biz.admin.client;

import com.lcsk42.biz.admin.client.fallback.SystemRoleClientFallbackFactory;
import com.lcsk42.biz.admin.common.constant.AdminConstant;
import com.lcsk42.biz.admin.model.dto.SystemMenuIdsDTO;
import com.lcsk42.biz.admin.model.dto.SystemOrgIdsDTO;
import com.lcsk42.biz.admin.model.dto.SystemPermissionIdsDTO;
import com.lcsk42.biz.admin.model.dto.SystemRoleDTO;
import com.lcsk42.biz.admin.model.vo.SystemMenuVO;
import com.lcsk42.biz.admin.model.vo.SystemOrgVO;
import com.lcsk42.biz.admin.model.vo.SystemPermissionVO;
import com.lcsk42.biz.admin.model.vo.SystemRoleVO;
import com.lcsk42.frameworks.starter.convention.model.response.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = AdminConstant.SERVICE_NAME,
        path = "/role",
        contextId = "SystemRoleClient",
        fallbackFactory = SystemRoleClientFallbackFactory.class)
public interface SystemRoleClient {

    @GetMapping("/page")
    @Operation(summary = "查询角色列表", description = "根据条件分页查询角色")
    PageResult<SystemRoleVO> page(@SpringQueryMap SystemRoleDTO systemRoleDTO);

    @GetMapping("/all")
    @Operation(summary = "查询全部角色", description = "查询全部角色列表")
    List<SystemRoleVO> all();

    @GetMapping("/{id}")
    @Operation(summary = "查询角色详情", description = "根据 ID 查询角色")
    SystemRoleVO get(@PathVariable Long id);

    @PostMapping
    @Operation(summary = "新增角色", description = "新增角色信息")
    SystemRoleVO create(@RequestBody SystemRoleDTO systemRoleDTO);

    @PutMapping
    @Operation(summary = "修改角色", description = "修改角色信息")
    SystemRoleVO update(@RequestBody SystemRoleDTO systemRoleDTO);

    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色", description = "根据 ID 删除角色")
    Boolean delete(@PathVariable Long id);

    @GetMapping("/{id}/menus")
    @Operation(summary = "查询角色菜单", description = "查询角色已绑定菜单")
    List<SystemMenuVO> listMenus(@PathVariable Long id);

    @PutMapping("/{id}/menus")
    @Operation(summary = "绑定角色菜单", description = "全量替换角色绑定菜单")
    List<SystemMenuVO> assignMenus(@PathVariable Long id,
            @RequestBody SystemMenuIdsDTO systemMenuIdsDTO);

    @GetMapping("/{id}/permissions")
    @Operation(summary = "查询角色权限", description = "查询角色已绑定权限")
    List<SystemPermissionVO> listPermissions(@PathVariable Long id);

    @PutMapping("/{id}/permissions")
    @Operation(summary = "绑定角色权限", description = "全量替换角色绑定权限")
    List<SystemPermissionVO> assignPermissions(@PathVariable Long id,
            @RequestBody SystemPermissionIdsDTO systemPermissionIdsDTO);

    @GetMapping("/{id}/orgs")
    @Operation(summary = "查询角色自定义数据范围组织", description = "查询 CUSTOM 数据范围角色绑定的组织")
    List<SystemOrgVO> listOrgs(@PathVariable Long id);

    @PutMapping("/{id}/orgs")
    @Operation(summary = "绑定角色自定义数据范围组织", description = "全量替换角色自定义数据范围组织")
    List<SystemOrgVO> assignOrgs(@PathVariable Long id,
            @RequestBody SystemOrgIdsDTO systemOrgIdsDTO);
}

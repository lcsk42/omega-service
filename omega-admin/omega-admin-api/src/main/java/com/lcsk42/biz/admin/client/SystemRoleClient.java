package com.lcsk42.biz.admin.client;

import com.lcsk42.biz.admin.client.fallback.SystemRoleClientFallbackFactory;
import com.lcsk42.biz.admin.common.constant.AdminConstant;
import com.lcsk42.biz.admin.model.dto.SystemRoleDTO;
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

@FeignClient(name = AdminConstant.SERVICE_NAME,
        path = "/role",
        contextId = "SystemRoleClient",
        fallbackFactory = SystemRoleClientFallbackFactory.class)
public interface SystemRoleClient {

    @GetMapping("/page")
    @Operation(summary = "查询角色列表", description = "根据条件分页查询角色")
    PageResult<SystemRoleVO> page(@SpringQueryMap SystemRoleDTO systemRoleDTO);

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
}

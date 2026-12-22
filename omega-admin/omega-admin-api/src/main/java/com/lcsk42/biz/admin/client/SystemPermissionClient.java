package com.lcsk42.biz.admin.client;

import com.lcsk42.biz.admin.client.fallback.SystemPermissionClientFallbackFactory;
import com.lcsk42.biz.admin.common.constant.AdminConstant;
import com.lcsk42.biz.admin.model.dto.SystemPermissionDTO;
import com.lcsk42.biz.admin.model.vo.SystemPermissionVO;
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
        path = "/permission",
        contextId = "SystemPermissionClient",
        fallbackFactory = SystemPermissionClientFallbackFactory.class)
public interface SystemPermissionClient {

    @GetMapping("/page")
    @Operation(summary = "查询权限列表", description = "根据条件分页查询权限")
    PageResult<SystemPermissionVO> page(
            @SpringQueryMap SystemPermissionDTO systemPermissionDTO);

    @GetMapping("/all")
    @Operation(summary = "查询全部权限", description = "查询全部权限列表")
    List<SystemPermissionVO> all();

    @GetMapping("/{id}")
    @Operation(summary = "查询权限详情", description = "根据 ID 查询权限")
    SystemPermissionVO get(@PathVariable Long id);

    @PostMapping
    @Operation(summary = "新增权限", description = "新增权限信息")
    SystemPermissionVO create(@RequestBody SystemPermissionDTO systemPermissionDTO);

    @PutMapping
    @Operation(summary = "修改权限", description = "修改权限信息")
    SystemPermissionVO update(@RequestBody SystemPermissionDTO systemPermissionDTO);

    @DeleteMapping("/{id}")
    @Operation(summary = "删除权限", description = "根据 ID 删除权限")
    Boolean delete(@PathVariable Long id);
}

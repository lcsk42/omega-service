package com.lcsk42.biz.admin.client;

import com.lcsk42.biz.admin.client.fallback.SystemMenuClientFallbackFactory;
import com.lcsk42.biz.admin.common.constant.AdminConstant;
import com.lcsk42.biz.admin.model.dto.SystemMenuDTO;
import com.lcsk42.biz.admin.model.vo.SystemMenuVO;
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
        path = "/menu",
        contextId = "SystemMenuClient",
        fallbackFactory = SystemMenuClientFallbackFactory.class)
public interface SystemMenuClient {

    @GetMapping("/page")
    @Operation(summary = "查询菜单信息", description = "根据条件查询菜单列表")
    PageResult<SystemMenuVO> page(@SpringQueryMap SystemMenuDTO systemMenuDTO);

    @GetMapping("/tree")
    @Operation(summary = "查询菜单树", description = "查询全部菜单树")
    List<SystemMenuVO> tree();

    @GetMapping("/{id}")
    @Operation(summary = "查询菜单详情", description = "根据 ID 查询菜单")
    SystemMenuVO get(@PathVariable Long id);

    @PostMapping
    @Operation(summary = "新增菜单", description = "新增菜单信息")
    SystemMenuVO create(@RequestBody SystemMenuDTO systemMenuDTO);

    @PutMapping
    @Operation(summary = "修改菜单", description = "修改菜单信息")
    SystemMenuVO update(@RequestBody SystemMenuDTO systemMenuDTO);

    @DeleteMapping("/{id}")
    @Operation(summary = "删除菜单", description = "根据 ID 删除菜单")
    Boolean delete(@PathVariable Long id);
}

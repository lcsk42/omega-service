package com.lcsk42.biz.admin.client;

import com.lcsk42.biz.admin.client.fallback.SystemOrgClientFallbackFactory;
import com.lcsk42.biz.admin.common.constant.AdminConstant;
import com.lcsk42.biz.admin.model.dto.SystemOrgDTO;
import com.lcsk42.biz.admin.model.vo.SystemOrgVO;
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
        path = "/org",
        contextId = "SystemOrgClient",
        fallbackFactory = SystemOrgClientFallbackFactory.class)
public interface SystemOrgClient {

    @GetMapping("/page")
    @Operation(summary = "查询组织列表", description = "根据条件分页查询组织")
    PageResult<SystemOrgVO> page(@SpringQueryMap SystemOrgDTO systemOrgDTO);

    @GetMapping("/tree")
    @Operation(summary = "查询组织树", description = "查询当前数据范围内的组织树")
    List<SystemOrgVO> tree();

    @GetMapping("/{id}")
    @Operation(summary = "查询组织详情", description = "根据 ID 查询组织")
    SystemOrgVO get(@PathVariable Long id);

    @PostMapping
    @Operation(summary = "新增组织", description = "新增组织信息")
    SystemOrgVO create(@RequestBody SystemOrgDTO systemOrgDTO);

    @PutMapping
    @Operation(summary = "修改组织", description = "修改组织信息")
    SystemOrgVO update(@RequestBody SystemOrgDTO systemOrgDTO);

    @DeleteMapping("/{id}")
    @Operation(summary = "删除组织", description = "根据 ID 删除组织")
    Boolean delete(@PathVariable Long id);
}

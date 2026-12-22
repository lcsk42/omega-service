package com.lcsk42.biz.admin.controller;

import com.lcsk42.biz.admin.common.exception.AdminErrorCode;
import com.lcsk42.biz.admin.model.convert.SystemMenuConverter;
import com.lcsk42.biz.admin.model.dto.SystemMenuDTO;
import com.lcsk42.biz.admin.model.po.SystemMenuPO;
import com.lcsk42.biz.admin.model.vo.SystemMenuVO;
import com.lcsk42.biz.admin.service.SystemMenuService;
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
@RequestMapping("/menu")
@RequiredArgsConstructor
@Tag(description = "菜单管理", name = "菜单管理")
public class SystemMenuController {

    private final SystemMenuService systemMenuService;

    @GetMapping("/page")
    @Operation(summary = "查询菜单信息", description = "根据条件查询菜单列表")
    public PageResult<SystemMenuVO> page(
            @ModelAttribute @ParameterObject SystemMenuDTO systemMenuDTO) {
        return PageResults.of(systemMenuService.page(systemMenuDTO),
                SystemMenuConverter.INSTANCE::toT);
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询菜单详情", description = "根据 ID 查询菜单")
    public SystemMenuVO get(@PathVariable Long id) {
        SystemMenuPO systemMenuPO = systemMenuService.getById(id);
        if (systemMenuPO == null) {
            throw AdminErrorCode.MENU_NOT_FOUND.toException();
        }
        return SystemMenuConverter.INSTANCE.toT(systemMenuPO);
    }

    @Log
    @PostMapping
    @Operation(summary = "新增菜单", description = "新增菜单信息")
    public SystemMenuVO create(@Valid @RequestBody SystemMenuDTO systemMenuDTO) {
        return SystemMenuConverter.INSTANCE.toT(systemMenuService.create(
                SystemMenuConverter.INSTANCE.toP(systemMenuDTO)));
    }

    @Log
    @PutMapping
    @Operation(summary = "修改菜单", description = "修改菜单信息")
    public SystemMenuVO update(@Valid @RequestBody SystemMenuDTO systemMenuDTO) {
        return SystemMenuConverter.INSTANCE.toT(systemMenuService.update(
                SystemMenuConverter.INSTANCE.toP(systemMenuDTO)));
    }

    @Log
    @DeleteMapping("/{id}")
    @Operation(summary = "删除菜单", description = "根据 ID 删除菜单")
    public Boolean delete(@PathVariable Long id) {
        return systemMenuService.delete(id);
    }
}

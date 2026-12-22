package com.lcsk42.biz.admin.controller;

import com.lcsk42.biz.admin.model.convert.SystemUserConverter;
import com.lcsk42.biz.admin.model.dto.SystemUserQueryDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserSaveDTO;
import com.lcsk42.biz.admin.model.vo.SystemUserAuthVO;
import com.lcsk42.biz.admin.model.vo.SystemUserVO;
import com.lcsk42.biz.admin.service.SystemUserService;
import com.lcsk42.frameworks.starter.convention.model.response.PageResult;
import com.lcsk42.frameworks.starter.database.mybatisplus.model.page.PageResults;
import com.lcsk42.frameworks.starter.log.core.annotation.Log;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/user")
@Tag(description = "用户管理", name = "用户管理")
public class SystemUserController {

    private final SystemUserService systemUserService;

    private final String internalApiSecret;

    public SystemUserController(
            SystemUserService systemUserService,
            @Value("${FRAMEWORK_INTERNAL_API_SECRET:${FRAMEWORK_GATEWAY_TOKEN_SECRET}}") String internalApiSecret) {
        this.systemUserService = systemUserService;
        this.internalApiSecret = internalApiSecret;
    }

    @GetMapping("/page")
    @Operation(summary = "查询用户列表", description = "根据条件分页查询用户")
    public PageResult<SystemUserVO> page(
            @ModelAttribute @ParameterObject SystemUserQueryDTO systemUserQueryDTO) {
        return PageResults.of(systemUserService.page(systemUserQueryDTO),
                SystemUserConverter.INSTANCE::toT);
    }

    @GetMapping("/{usernameOrEmailOrMobile}")
    @Operation(summary = "查询用户信息", description = "通过用户名/邮箱/手机号")
    public SystemUserVO getByUsernameOrEmailOrMobile(@PathVariable String usernameOrEmailOrMobile) {
        return systemUserService.getByUsernameOrEmailOrMobile(usernameOrEmailOrMobile)
                .map(SystemUserConverter.INSTANCE::toT)
                .orElseGet(SystemUserVO::new);
    }

    @GetMapping("/auth/{usernameOrEmailOrMobile}")
    @Operation(summary = "查询用户认证信息", description = "内部接口，通过用户名/邮箱/手机号查询密码哈希")
    public SystemUserAuthVO getAuthByUsernameOrEmailOrMobile(
            @PathVariable String usernameOrEmailOrMobile,
            @RequestHeader("X-Internal-Secret") String internalSecret) {
        if (internalSecret == null || internalApiSecret == null
                || !MessageDigest.isEqual(
                        internalApiSecret.getBytes(StandardCharsets.UTF_8),
                        internalSecret.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Forbidden");
        }
        return systemUserService.getByUsernameOrEmailOrMobile(usernameOrEmailOrMobile)
                .map(SystemUserConverter.INSTANCE::toAuth)
                .orElse(null);
    }

    @GetMapping("/id/{id}")
    @Operation(summary = "查询用户信息", description = "通过用户 ID")
    public SystemUserVO get(@PathVariable Long id) {
        return Optional.ofNullable(systemUserService.getById(id))
                .map(SystemUserConverter.INSTANCE::toT)
                .orElse(null);
    }

    @Log
    @PostMapping
    @Operation(summary = "新增用户", description = "新增用户信息")
    public SystemUserVO create(@Valid @RequestBody SystemUserSaveDTO systemUserSaveDTO) {
        return SystemUserConverter.INSTANCE.toT(systemUserService.create(systemUserSaveDTO));
    }

    @Log
    @PutMapping
    @Operation(summary = "修改用户", description = "修改用户信息，密码留空则不修改")
    public SystemUserVO update(@Valid @RequestBody SystemUserSaveDTO systemUserSaveDTO) {
        return SystemUserConverter.INSTANCE.toT(systemUserService.update(systemUserSaveDTO));
    }

    @Log
    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "根据 ID 删除用户")
    public Boolean delete(@PathVariable Long id) {
        return systemUserService.delete(id);
    }
}

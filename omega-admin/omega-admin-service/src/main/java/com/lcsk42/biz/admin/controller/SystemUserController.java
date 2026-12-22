package com.lcsk42.biz.admin.controller;

import com.lcsk42.biz.admin.common.exception.AdminErrorCode;
import com.lcsk42.biz.admin.model.convert.SystemMenuConverter;
import com.lcsk42.biz.admin.model.convert.SystemPermissionConverter;
import com.lcsk42.biz.admin.model.convert.SystemRoleConverter;
import com.lcsk42.biz.admin.model.convert.SystemUserConverter;
import com.lcsk42.biz.admin.model.dto.SystemPasswordDTO;
import com.lcsk42.biz.admin.model.dto.SystemRoleIdsDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserPasswordChangeDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserProfileDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserQueryDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserRegisterDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserSaveDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserStatusDTO;
import com.lcsk42.biz.admin.model.vo.SystemMenuVO;
import com.lcsk42.biz.admin.model.vo.SystemPermissionVO;
import com.lcsk42.biz.admin.model.vo.SystemRoleVO;
import com.lcsk42.biz.admin.model.vo.SystemUserAuthVO;
import com.lcsk42.biz.admin.model.po.SystemMenuPO;
import com.lcsk42.biz.admin.model.vo.SystemUserVO;
import com.lcsk42.biz.admin.service.SystemUserService;
import com.lcsk42.frameworks.starter.cache.core.Cache;
import com.lcsk42.frameworks.starter.common.util.UserContext;
import com.lcsk42.frameworks.starter.core.util.CacheUtil;
import com.lcsk42.frameworks.starter.convention.model.response.PageResult;
import com.lcsk42.frameworks.starter.database.mybatisplus.model.page.PageResults;
import com.lcsk42.frameworks.starter.log.core.annotation.Log;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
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
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/user")
@Tag(description = "用户管理", name = "用户管理")
public class SystemUserController {

    private static final int MAX_REGISTER_ATTEMPTS = 5;
    private static final Duration REGISTER_LIMIT_WINDOW = Duration.ofMinutes(10);

    private final SystemUserService systemUserService;

    private final String internalApiSecret;

    private final Cache cache;

    public SystemUserController(
            SystemUserService systemUserService,
            @Value("${FRAMEWORK_INTERNAL_API_SECRET}") String internalApiSecret,
            Cache cache) {
        this.systemUserService = systemUserService;
        this.internalApiSecret = internalApiSecret;
        this.cache = cache;
    }

    @GetMapping("/page")
    @Operation(summary = "查询用户列表", description = "根据条件分页查询用户")
    @PreAuthorize("@permissionChecker.has('admin:user:list')")
    public PageResult<SystemUserVO> page(
            @ModelAttribute @ParameterObject SystemUserQueryDTO systemUserQueryDTO) {
        return PageResults.of(systemUserService.page(systemUserQueryDTO),
                SystemUserConverter.INSTANCE::toT);
    }

    @Log
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "公开注册账号")
    public SystemUserVO register(@Valid @RequestBody SystemUserRegisterDTO systemUserRegisterDTO) {
        String identifier = StringUtils.trimToEmpty(systemUserRegisterDTO.getUsername())
                .toLowerCase(Locale.ROOT);
        String limitKey = CacheUtil.buildKey("admin", "register", "limit", identifier);
        long attempts = cache.incr(limitKey);
        if (attempts == 1) {
            cache.expire(limitKey, REGISTER_LIMIT_WINDOW);
        }
        if (attempts > MAX_REGISTER_ATTEMPTS) {
            throw AdminErrorCode.REGISTER_TOO_FREQUENT.toException();
        }
        return SystemUserConverter.INSTANCE.toT(
                systemUserService.register(systemUserRegisterDTO));
    }

    @GetMapping("/{usernameOrEmailOrMobile}")
    @Operation(summary = "查询用户信息", description = "通过用户名/邮箱/手机号")
    @PreAuthorize("@permissionChecker.has('admin:user:list')")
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
                .map(systemUserPO -> {
                    var authVO = SystemUserConverter.INSTANCE.toAuth(systemUserPO);
                    authVO.setRoleCodes(systemUserService.listRoleCodes(systemUserPO.getId()));
                    authVO.setPermissionCodes(
                            systemUserService.listPermissionCodes(systemUserPO.getId()));
                    return authVO;
                })
                .orElse(null);
    }

    @GetMapping("/id/{id}")
    @Operation(summary = "查询用户信息", description = "通过用户 ID")
    @PreAuthorize("@permissionChecker.has('admin:user:list')")
    public SystemUserVO get(@PathVariable Long id) {
        var systemUserPO = systemUserService.getById(id);
        if (systemUserPO == null) {
            return null;
        }
        systemUserService.assertUserAccessible(id);
        return SystemUserConverter.INSTANCE.toT(systemUserPO);
    }

    @Log
    @PostMapping
    @Operation(summary = "新增用户", description = "新增用户信息")
    @PreAuthorize("@permissionChecker.has('admin:user:create')")
    public SystemUserVO create(@Valid @RequestBody SystemUserSaveDTO systemUserSaveDTO) {
        return SystemUserConverter.INSTANCE.toT(systemUserService.create(systemUserSaveDTO));
    }

    @Log
    @PutMapping
    @Operation(summary = "修改用户", description = "修改用户信息，密码留空则不修改")
    @PreAuthorize("@permissionChecker.has('admin:user:update')")
    public SystemUserVO update(@Valid @RequestBody SystemUserSaveDTO systemUserSaveDTO) {
        return SystemUserConverter.INSTANCE.toT(systemUserService.update(systemUserSaveDTO));
    }

    @Log
    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "根据 ID 删除用户")
    @PreAuthorize("@permissionChecker.has('admin:user:delete')")
    public Boolean delete(@PathVariable Long id) {
        return systemUserService.delete(id);
    }

    @Log
    @PutMapping("/{id}/password")
    @Operation(summary = "重置用户密码", description = "重置指定用户密码")
    @PreAuthorize("@permissionChecker.has('admin:user:reset-password')")
    public Boolean resetPassword(@PathVariable Long id,
            @Valid @RequestBody SystemPasswordDTO systemPasswordDTO) {
        systemUserService.resetPassword(id, systemPasswordDTO.getPassword());
        return Boolean.TRUE;
    }

    @GetMapping("/{id}/roles")
    @Operation(summary = "查询用户角色", description = "查询用户已绑定角色")
    @PreAuthorize("@permissionChecker.hasAny('admin:user:list', 'admin:user:assign-role')")
    public List<SystemRoleVO> listRoles(@PathVariable Long id) {
        return systemUserService.listRoles(id).stream()
                .map(SystemRoleConverter.INSTANCE::toV)
                .toList();
    }

    @Log
    @PutMapping("/{id}/roles")
    @Operation(summary = "绑定用户角色", description = "全量替换用户绑定角色")
    @PreAuthorize("@permissionChecker.has('admin:user:assign-role')")
    public List<SystemRoleVO> assignRoles(@PathVariable Long id,
            @Valid @RequestBody SystemRoleIdsDTO systemRoleIdsDTO) {
        systemUserService.assignRoles(id, systemRoleIdsDTO.getRoleIds());
        return listRoles(id);
    }

    @GetMapping("/{id}/menus")
    @Operation(summary = "查询用户菜单", description = "查询用户角色聚合后的菜单")
    @PreAuthorize("@permissionChecker.has('admin:user:list')")
    public List<SystemMenuVO> listMenus(@PathVariable Long id) {
        return systemUserService.listMenus(id).stream()
                .map(SystemMenuConverter.INSTANCE::toT)
                .toList();
    }

    @GetMapping("/{id}/permissions")
    @Operation(summary = "查询用户权限", description = "查询用户角色聚合后的权限")
    @PreAuthorize("@permissionChecker.has('admin:user:list')")
    public List<SystemPermissionVO> listPermissions(@PathVariable Long id) {
        return systemUserService.listPermissions(id).stream()
                .map(SystemPermissionConverter.INSTANCE::toV)
                .toList();
    }

    @GetMapping("/me/roles")
    @Operation(summary = "当前用户角色", description = "查询当前登录用户的角色")
    public List<SystemRoleVO> myRoles() {
        return listRoles(currentUserId());
    }

    @GetMapping("/me/menus")
    @Operation(summary = "当前用户菜单", description = "查询当前登录用户的菜单")
    public List<SystemMenuVO> myMenus() {
        return listMenus(currentUserId());
    }

    @GetMapping("/me/permissions")
    @Operation(summary = "当前用户权限", description = "查询当前登录用户的权限")
    public List<SystemPermissionVO> myPermissions() {
        return listPermissions(currentUserId());
    }

    @GetMapping("/me")
    @Operation(summary = "当前用户信息", description = "查询当前登录用户信息")
    public SystemUserVO me() {
        Long userId = currentUserId();
        return Optional.ofNullable(systemUserService.getById(userId))
                .map(SystemUserConverter.INSTANCE::toT)
                .orElseThrow(AdminErrorCode.USER_NOT_FOUND::toException);
    }

    @Log
    @PutMapping("/me")
    @Operation(summary = "修改个人信息", description = "修改当前登录用户信息")
    public SystemUserVO updateMe(@Valid @RequestBody SystemUserProfileDTO systemUserProfileDTO) {
        return SystemUserConverter.INSTANCE.toT(
                systemUserService.updateProfile(currentUserId(), systemUserProfileDTO));
    }

    @Log
    @PutMapping("/me/password")
    @Operation(summary = "修改个人密码", description = "修改当前登录用户密码")
    public Boolean changePassword(
            @Valid @RequestBody SystemUserPasswordChangeDTO systemUserPasswordChangeDTO) {
        systemUserService.changePassword(currentUserId(),
                systemUserPasswordChangeDTO.getOldPassword(),
                systemUserPasswordChangeDTO.getNewPassword());
        return Boolean.TRUE;
    }

    @GetMapping("/me/menu-tree")
    @Operation(summary = "当前用户菜单树", description = "查询当前登录用户的菜单树")
    public List<SystemMenuVO> myMenuTree() {
        return buildMenuTree(systemUserService.listMenus(currentUserId()));
    }

    @Log
    @PutMapping("/{id}/status")
    @Operation(summary = "启用/禁用用户", description = "修改用户禁用状态")
    @PreAuthorize("@permissionChecker.has('admin:user:status')")
    public SystemUserVO updateStatus(@PathVariable Long id,
            @Valid @RequestBody SystemUserStatusDTO systemUserStatusDTO) {
        return SystemUserConverter.INSTANCE.toT(
                systemUserService.updateStatus(id, systemUserStatusDTO.getDisabled()));
    }

    private List<SystemMenuVO> buildMenuTree(List<SystemMenuPO> menus) {
        Map<Long, SystemMenuVO> nodes = new LinkedHashMap<>();
        for (SystemMenuPO menuPO : menus) {
            nodes.put(menuPO.getId(), SystemMenuConverter.INSTANCE.toT(menuPO));
        }
        List<SystemMenuVO> roots = new ArrayList<>();
        for (SystemMenuPO menuPO : menus) {
            SystemMenuVO node = nodes.get(menuPO.getId());
            Long parentId = menuPO.getParentId();
            if (parentId != null && parentId != 0L && nodes.containsKey(parentId)
                    && !parentId.equals(menuPO.getId())) {
                SystemMenuVO parent = nodes.get(parentId);
                if (parent.getChildren() == null) {
                    parent.setChildren(new ArrayList<>());
                }
                parent.getChildren().add(node);
            } else {
                roots.add(node);
            }
        }
        return roots;
    }

    private Long currentUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        return userId;
    }
}

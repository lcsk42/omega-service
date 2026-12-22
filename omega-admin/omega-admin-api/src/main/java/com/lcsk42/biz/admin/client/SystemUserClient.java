package com.lcsk42.biz.admin.client;

import com.lcsk42.biz.admin.client.fallback.SystemUserClientFallbackFactory;
import com.lcsk42.biz.admin.common.constant.AdminConstant;
import com.lcsk42.biz.admin.model.dto.SystemPasswordDTO;
import com.lcsk42.biz.admin.model.dto.SystemRoleIdsDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserQueryDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserSaveDTO;
import com.lcsk42.biz.admin.model.vo.SystemMenuVO;
import com.lcsk42.biz.admin.model.vo.SystemPermissionVO;
import com.lcsk42.biz.admin.model.vo.SystemRoleVO;
import com.lcsk42.biz.admin.model.vo.SystemUserAuthVO;
import com.lcsk42.biz.admin.model.vo.SystemUserVO;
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
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@FeignClient(name = AdminConstant.SERVICE_NAME,
        path = "/user",
        contextId = "SystemUserClient",
        fallbackFactory = SystemUserClientFallbackFactory.class)
public interface SystemUserClient {

    @GetMapping("/page")
    @Operation(summary = "查询用户列表", description = "根据条件分页查询用户")
    PageResult<SystemUserVO> page(@SpringQueryMap SystemUserQueryDTO systemUserQueryDTO);

    @GetMapping("/{usernameOrEmailOrMobile}")
    @Operation(summary = "查询用户信息", description = "通过用户名/邮箱/手机号")
    SystemUserVO getByUsernameOrEmailOrMobile(@PathVariable String usernameOrEmailOrMobile);

    @GetMapping("/auth/{usernameOrEmailOrMobile}")
    @Operation(summary = "查询用户认证信息", description = "内部接口，通过用户名/邮箱/手机号查询密码哈希")
    SystemUserAuthVO getAuthByUsernameOrEmailOrMobile(
            @PathVariable String usernameOrEmailOrMobile,
            @RequestHeader("X-Internal-Secret") String internalSecret);

    @GetMapping("/id/{id}")
    @Operation(summary = "查询用户信息", description = "通过用户 ID")
    SystemUserVO get(@PathVariable Long id);

    @PostMapping
    @Operation(summary = "新增用户", description = "新增用户信息")
    SystemUserVO create(@RequestBody SystemUserSaveDTO systemUserSaveDTO);

    @PutMapping
    @Operation(summary = "修改用户", description = "修改用户信息")
    SystemUserVO update(@RequestBody SystemUserSaveDTO systemUserSaveDTO);

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "根据 ID 删除用户")
    Boolean delete(@PathVariable Long id);

    @GetMapping("/{id}/roles")
    @Operation(summary = "查询用户角色", description = "查询用户已绑定角色")
    List<SystemRoleVO> listRoles(@PathVariable Long id);

    @PutMapping("/{id}/roles")
    @Operation(summary = "绑定用户角色", description = "全量替换用户绑定角色")
    List<SystemRoleVO> assignRoles(@PathVariable Long id,
            @RequestBody SystemRoleIdsDTO systemRoleIdsDTO);

    @GetMapping("/{id}/menus")
    @Operation(summary = "查询用户菜单", description = "查询用户角色聚合后的菜单")
    List<SystemMenuVO> listMenus(@PathVariable Long id);

    @GetMapping("/{id}/permissions")
    @Operation(summary = "查询用户权限", description = "查询用户角色聚合后的权限")
    List<SystemPermissionVO> listPermissions(@PathVariable Long id);

    @PutMapping("/{id}/password")
    @Operation(summary = "重置用户密码", description = "重置指定用户密码")
    Boolean resetPassword(@PathVariable Long id,
            @RequestBody SystemPasswordDTO systemPasswordDTO);
}

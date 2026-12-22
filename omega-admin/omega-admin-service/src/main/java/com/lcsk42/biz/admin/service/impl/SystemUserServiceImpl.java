package com.lcsk42.biz.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.admin.common.exception.AdminErrorCode;
import com.lcsk42.biz.admin.mapper.SystemMenuMapper;
import com.lcsk42.biz.admin.mapper.SystemPermissionMapper;
import com.lcsk42.biz.admin.mapper.SystemRoleMapper;
import com.lcsk42.biz.admin.mapper.SystemRoleMenuMapper;
import com.lcsk42.biz.admin.mapper.SystemRolePermissionMapper;
import com.lcsk42.biz.admin.mapper.SystemUserMapper;
import com.lcsk42.biz.admin.mapper.SystemUserRoleMapper;
import com.lcsk42.biz.admin.model.dto.SystemUserQueryDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserSaveDTO;
import com.lcsk42.biz.admin.model.po.SystemMenuPO;
import com.lcsk42.biz.admin.model.po.SystemPermissionPO;
import com.lcsk42.biz.admin.model.po.SystemRoleMenuPO;
import com.lcsk42.biz.admin.model.po.SystemRolePO;
import com.lcsk42.biz.admin.model.po.SystemRolePermissionPO;
import com.lcsk42.biz.admin.model.po.SystemUserPO;
import com.lcsk42.biz.admin.model.po.SystemUserRolePO;
import com.lcsk42.biz.admin.service.SystemUserService;
import com.lcsk42.biz.admin.support.DataScopeResolver;
import com.lcsk42.biz.admin.support.DataScopeResult;
import com.lcsk42.biz.admin.util.PageUtils;
import com.lcsk42.biz.admin.util.PasswordUtil;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SystemUserServiceImpl extends ServiceImpl<SystemUserMapper, SystemUserPO>
        implements SystemUserService {

    private final SystemUserRoleMapper systemUserRoleMapper;

    private final SystemRoleMapper systemRoleMapper;

    private final SystemRoleMenuMapper systemRoleMenuMapper;

    private final SystemMenuMapper systemMenuMapper;

    private final SystemRolePermissionMapper systemRolePermissionMapper;

    private final SystemPermissionMapper systemPermissionMapper;

    private final DataScopeResolver dataScopeResolver;

    @Override
    public Optional<SystemUserPO> getByUsernameOrEmailOrMobile(String usernameOrMailOrPhone) {
        if (StringUtils.isBlank(usernameOrMailOrPhone)) {
            return Optional.empty();
        }
        String value = usernameOrMailOrPhone.trim();
        return lambdaQuery()
                .and(wrapper -> wrapper.eq(SystemUserPO::getUsername, value)
                        .or().eq(SystemUserPO::getEmail, value)
                        .or().eq(SystemUserPO::getMobile, value))
                .last("LIMIT 1")
                .oneOpt();
    }

    @Override
    public Page<SystemUserPO> page(SystemUserQueryDTO systemUserQueryDTO) {
        DataScopeResult dataScope = dataScopeResolver.resolveCurrent();
        if (dataScope.hasNoUserAccess()) {
            return new Page<>(PageUtils.current(systemUserQueryDTO),
                    PageUtils.size(systemUserQueryDTO), 0);
        }
        var query = lambdaQuery()
                .eq(systemUserQueryDTO.getOrgId() != null, SystemUserPO::getOrgId,
                        systemUserQueryDTO.getOrgId())
                .like(StringUtils.isNotBlank(systemUserQueryDTO.getUsername()),
                        SystemUserPO::getUsername, systemUserQueryDTO.getUsername())
                .like(StringUtils.isNotBlank(systemUserQueryDTO.getEmail()), SystemUserPO::getEmail,
                        systemUserQueryDTO.getEmail())
                .like(StringUtils.isNotBlank(systemUserQueryDTO.getMobile()),
                        SystemUserPO::getMobile,
                        systemUserQueryDTO.getMobile())
                .eq(systemUserQueryDTO.getGender() != null, SystemUserPO::getGender,
                        systemUserQueryDTO.getGender())
                .eq(systemUserQueryDTO.getDisabled() != null, SystemUserPO::getDisabled,
                        systemUserQueryDTO.getDisabled())
                .orderByDesc(SystemUserPO::getCreateTime);
        if (!dataScope.all()) {
            query.and(wrapper -> {
                boolean hasOrgScope = !dataScope.userOrgIds().isEmpty();
                if (hasOrgScope) {
                    wrapper.in(SystemUserPO::getOrgId, dataScope.userOrgIds());
                }
                if (!dataScope.selfUserIds().isEmpty()) {
                    if (hasOrgScope) {
                        wrapper.or();
                    }
                    wrapper.in(SystemUserPO::getId, dataScope.selfUserIds());
                }
            });
        }
        return query.page(new Page<>(PageUtils.current(systemUserQueryDTO),
                PageUtils.size(systemUserQueryDTO)));
    }

    @Override
    public SystemUserPO create(SystemUserSaveDTO systemUserSaveDTO) {
        validatePassword(systemUserSaveDTO.getPassword(), true);
        if (usernameExists(systemUserSaveDTO.getUsername(), null)) {
            throw AdminErrorCode.USERNAME_EXISTS.toException();
        }
        assertOrgInScope(systemUserSaveDTO.getOrgId(), false);
        SystemUserPO systemUserPO = new SystemUserPO();
        applyUserFields(systemUserPO, systemUserSaveDTO);
        updatePasswordHash(systemUserPO, systemUserSaveDTO.getPassword());
        save(systemUserPO);
        return getById(systemUserPO.getId());
    }

    @Override
    public SystemUserPO update(SystemUserSaveDTO systemUserSaveDTO) {
        if (systemUserSaveDTO.getId() == null) {
            throw AdminErrorCode.ID_REQUIRED.toException();
        }
        SystemUserPO existing = getById(systemUserSaveDTO.getId());
        if (existing == null) {
            throw AdminErrorCode.USER_NOT_FOUND.toException();
        }
        assertUserAccessible(systemUserSaveDTO.getId());
        if (systemUserSaveDTO.getOrgId() != null) {
            assertOrgInScope(systemUserSaveDTO.getOrgId(), true);
        }
        if (StringUtils.isNotBlank(systemUserSaveDTO.getUsername())
                && usernameExists(systemUserSaveDTO.getUsername(), systemUserSaveDTO.getId())) {
            throw AdminErrorCode.USERNAME_EXISTS.toException();
        }
        applyUserFields(existing, systemUserSaveDTO);
        if (StringUtils.isNotBlank(systemUserSaveDTO.getPassword())) {
            validatePassword(systemUserSaveDTO.getPassword(), true);
            updatePasswordHash(existing, systemUserSaveDTO.getPassword());
        }
        updateById(existing);
        return getById(systemUserSaveDTO.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Long id) {
        SystemUserPO existing = getById(id);
        if (existing == null) {
            throw AdminErrorCode.USER_NOT_FOUND.toException();
        }
        assertUserAccessible(id);
        if (Boolean.TRUE.equals(existing.getInternal())) {
            throw AdminErrorCode.INTERNAL_USER_PROTECTED.toException();
        }
        systemUserRoleMapper.delete(new LambdaQueryWrapper<SystemUserRolePO>()
                .eq(SystemUserRolePO::getUserId, id));
        return removeById(id);
    }

    @Override
    public void resetPassword(Long id, String password) {
        SystemUserPO existing = getById(id);
        if (existing == null) {
            throw AdminErrorCode.USER_NOT_FOUND.toException();
        }
        assertUserAccessible(id);
        validatePassword(password, true);
        updatePasswordHash(existing, password);
        updateById(existing);
    }

    @Override
    public List<SystemRolePO> listRoles(Long userId) {
        requireUser(userId);
        assertUserAccessible(userId);
        List<Long> roleIds = listRoleIds(userId);
        if (roleIds.isEmpty()) {
            return List.of();
        }
        return systemRoleMapper.selectList(new LambdaQueryWrapper<SystemRolePO>()
                .in(SystemRolePO::getId, roleIds)
                .orderByAsc(SystemRolePO::getSortOrder));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, List<Long> roleIds) {
        requireUser(userId);
        assertUserAccessible(userId);
        List<Long> normalizedIds = normalizeIds(roleIds);
        validateRolesExist(normalizedIds);
        systemUserRoleMapper.delete(new LambdaQueryWrapper<SystemUserRolePO>()
                .eq(SystemUserRolePO::getUserId, userId));
        for (Long roleId : normalizedIds) {
            SystemUserRolePO relation = new SystemUserRolePO();
            relation.setUserId(userId);
            relation.setRoleId(roleId);
            systemUserRoleMapper.insert(relation);
        }
    }

    @Override
    public List<SystemMenuPO> listMenus(Long userId) {
        requireUser(userId);
        assertUserAccessible(userId);
        List<Long> roleIds = listRoleIds(userId);
        if (roleIds.isEmpty()) {
            return List.of();
        }
        List<Long> menuIds = systemRoleMenuMapper.lambdaQuery()
                .in(SystemRoleMenuPO::getRoleId, roleIds)
                .list()
                .stream()
                .map(SystemRoleMenuPO::getMenuId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (menuIds.isEmpty()) {
            return List.of();
        }
        return systemMenuMapper.selectList(new LambdaQueryWrapper<SystemMenuPO>()
                .in(SystemMenuPO::getId, menuIds)
                .orderByAsc(SystemMenuPO::getSortOrder));
    }

    @Override
    public List<SystemPermissionPO> listPermissions(Long userId) {
        requireUser(userId);
        assertUserAccessible(userId);
        List<Long> roleIds = listRoleIds(userId);
        if (roleIds.isEmpty()) {
            return List.of();
        }
        List<Long> permissionIds = systemRolePermissionMapper.lambdaQuery()
                .in(SystemRolePermissionPO::getRoleId, roleIds)
                .list()
                .stream()
                .map(SystemRolePermissionPO::getPermissionId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (permissionIds.isEmpty()) {
            return List.of();
        }
        return systemPermissionMapper.selectList(new LambdaQueryWrapper<SystemPermissionPO>()
                .in(SystemPermissionPO::getId, permissionIds)
                .orderByAsc(SystemPermissionPO::getSortOrder));
    }

    @Override
    public void assertUserAccessible(Long userId) {
        if (userId == null) {
            throw AdminErrorCode.ACCESS_DENIED.toException();
        }
        DataScopeResult dataScope = dataScopeResolver.resolveCurrent();
        if (dataScope.all() || dataScope.selfUserIds().contains(userId)) {
            return;
        }
        if (!dataScope.userOrgIds().isEmpty()) {
            SystemUserPO target = getById(userId);
            if (target != null && target.getOrgId() != null
                    && dataScope.userOrgIds().contains(target.getOrgId())) {
                return;
            }
        }
        throw AdminErrorCode.ACCESS_DENIED.toException();
    }

    private void assertOrgInScope(Long orgId, boolean allowNullOrg) {
        DataScopeResult dataScope = dataScopeResolver.resolveCurrent();
        if (dataScope.all()) {
            return;
        }
        if (orgId == null) {
            if (allowNullOrg) {
                return;
            }
            throw AdminErrorCode.ACCESS_DENIED.toException();
        }
        if (!dataScope.userOrgIds().contains(orgId)) {
            throw AdminErrorCode.ACCESS_DENIED.toException();
        }
    }

    private List<Long> listRoleIds(Long userId) {
        return systemUserRoleMapper.lambdaQuery()
                .eq(SystemUserRolePO::getUserId, userId)
                .list()
                .stream()
                .map(SystemUserRolePO::getRoleId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private void validateRolesExist(List<Long> roleIds) {
        if (roleIds.isEmpty()) {
            return;
        }
        List<SystemRolePO> roles = systemRoleMapper.selectList(
                new LambdaQueryWrapper<SystemRolePO>()
                        .select(SystemRolePO::getId)
                        .in(SystemRolePO::getId, roleIds));
        if (roles.size() != roleIds.size()) {
            throw AdminErrorCode.ROLE_NOT_FOUND.toException();
        }
    }

    private void requireUser(Long userId) {
        if (userId == null || getById(userId) == null) {
            throw AdminErrorCode.USER_NOT_FOUND.toException();
        }
    }

    private List<Long> normalizeIds(List<Long> ids) {
        if (ids == null) {
            return List.of();
        }
        return ids.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private void applyUserFields(SystemUserPO po, SystemUserSaveDTO dto) {
        po.setOrgId(dto.getOrgId());
        po.setUsername(dto.getUsername());
        po.setEmail(dto.getEmail());
        po.setMobile(dto.getMobile());
        po.setGender(dto.getGender());
        po.setAvatar(dto.getAvatar());
        po.setInternal(dto.getInternal());
        po.setDisabled(dto.getDisabled());
    }

    private void updatePasswordHash(SystemUserPO po, String rawPassword) {
        String salt = PasswordUtil.generateSalt();
        po.setSalt(salt);
        po.setPassword(PasswordUtil.hashPassword(rawPassword, salt));
        po.setLastPasswordUpdateTime(LocalDateTime.now());
    }

    private void validatePassword(String password, boolean required) {
        if (StringUtils.isBlank(password)) {
            if (!required) {
                return;
            }
            throw AdminErrorCode.PASSWORD_INVALID.toException();
        }
        if (password.length() < 8) {
            throw AdminErrorCode.PASSWORD_INVALID.toException();
        }
    }

    private boolean usernameExists(String username, Long excludeId) {
        return lambdaQuery()
                .eq(SystemUserPO::getUsername, username)
                .ne(excludeId != null, SystemUserPO::getId, excludeId)
                .last("LIMIT 1")
                .oneOpt()
                .isPresent();
    }
}

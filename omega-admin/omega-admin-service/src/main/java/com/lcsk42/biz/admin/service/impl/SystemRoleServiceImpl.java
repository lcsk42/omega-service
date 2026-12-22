package com.lcsk42.biz.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.admin.common.exception.AdminErrorCode;
import com.lcsk42.biz.admin.mapper.SystemMenuMapper;
import com.lcsk42.biz.admin.mapper.SystemOrgMapper;
import com.lcsk42.biz.admin.mapper.SystemPermissionMapper;
import com.lcsk42.biz.admin.mapper.SystemRoleMapper;
import com.lcsk42.biz.admin.mapper.SystemRoleMenuMapper;
import com.lcsk42.biz.admin.mapper.SystemRoleOrgMapper;
import com.lcsk42.biz.admin.mapper.SystemRolePermissionMapper;
import com.lcsk42.biz.admin.mapper.SystemUserRoleMapper;
import com.lcsk42.biz.admin.model.dto.SystemRoleDTO;
import com.lcsk42.biz.admin.model.po.SystemMenuPO;
import com.lcsk42.biz.admin.model.po.SystemOrgPO;
import com.lcsk42.biz.admin.model.po.SystemPermissionPO;
import com.lcsk42.biz.admin.model.po.SystemRoleMenuPO;
import com.lcsk42.biz.admin.model.po.SystemRoleOrgPO;
import com.lcsk42.biz.admin.model.po.SystemRolePO;
import com.lcsk42.biz.admin.model.po.SystemRolePermissionPO;
import com.lcsk42.biz.admin.model.po.SystemUserRolePO;
import com.lcsk42.biz.admin.service.SystemRoleService;
import com.lcsk42.biz.admin.util.PageUtils;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class SystemRoleServiceImpl extends ServiceImpl<SystemRoleMapper, SystemRolePO>
        implements SystemRoleService {

    private final SystemUserRoleMapper systemUserRoleMapper;

    private final SystemRoleMenuMapper systemRoleMenuMapper;

    private final SystemMenuMapper systemMenuMapper;

    private final SystemRolePermissionMapper systemRolePermissionMapper;

    private final SystemPermissionMapper systemPermissionMapper;

    private final SystemRoleOrgMapper systemRoleOrgMapper;

    private final SystemOrgMapper systemOrgMapper;

    @Override
    public Page<SystemRolePO> page(SystemRoleDTO systemRoleDTO) {
        return lambdaQuery()
                .like(StringUtils.isNotBlank(systemRoleDTO.getRoleCode()),
                        SystemRolePO::getRoleCode, systemRoleDTO.getRoleCode())
                .like(StringUtils.isNotBlank(systemRoleDTO.getRoleName()),
                        SystemRolePO::getRoleName, systemRoleDTO.getRoleName())
                .eq(systemRoleDTO.getDataScope() != null, SystemRolePO::getDataScope,
                        systemRoleDTO.getDataScope())
                .orderByAsc(SystemRolePO::getSortOrder)
                .page(new Page<>(PageUtils.current(systemRoleDTO), PageUtils.size(systemRoleDTO)));
    }

    @Override
    public SystemRolePO create(SystemRolePO systemRolePO) {
        if (roleCodeExists(systemRolePO.getRoleCode(), null)) {
            throw AdminErrorCode.ROLE_CODE_EXISTS.toException();
        }
        systemRolePO.setId(null);
        save(systemRolePO);
        return getById(systemRolePO.getId());
    }

    @Override
    public SystemRolePO update(SystemRolePO systemRolePO) {
        if (systemRolePO.getId() == null) {
            throw AdminErrorCode.ID_REQUIRED.toException();
        }
        if (getById(systemRolePO.getId()) == null) {
            throw AdminErrorCode.ROLE_NOT_FOUND.toException();
        }
        if (StringUtils.isNotBlank(systemRolePO.getRoleCode())
                && roleCodeExists(systemRolePO.getRoleCode(), systemRolePO.getId())) {
            throw AdminErrorCode.ROLE_CODE_EXISTS.toException();
        }
        updateById(systemRolePO);
        return getById(systemRolePO.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Long id) {
        requireRole(id);
        systemUserRoleMapper.delete(new LambdaQueryWrapper<SystemUserRolePO>()
                .eq(SystemUserRolePO::getRoleId, id));
        systemRoleMenuMapper.delete(new LambdaQueryWrapper<SystemRoleMenuPO>()
                .eq(SystemRoleMenuPO::getRoleId, id));
        systemRolePermissionMapper.delete(new LambdaQueryWrapper<SystemRolePermissionPO>()
                .eq(SystemRolePermissionPO::getRoleId, id));
        systemRoleOrgMapper.delete(new LambdaQueryWrapper<SystemRoleOrgPO>()
                .eq(SystemRoleOrgPO::getRoleId, id));
        return removeById(id);
    }

    @Override
    public List<SystemMenuPO> listMenus(Long roleId) {
        requireRole(roleId);
        List<Long> menuIds = systemRoleMenuMapper.lambdaQuery()
                .eq(SystemRoleMenuPO::getRoleId, roleId)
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
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(Long roleId, List<Long> menuIds) {
        requireRole(roleId);
        List<Long> normalizedIds = normalizeIds(menuIds);
        validateMenusExist(normalizedIds);
        systemRoleMenuMapper.delete(new LambdaQueryWrapper<SystemRoleMenuPO>()
                .eq(SystemRoleMenuPO::getRoleId, roleId));
        for (Long menuId : normalizedIds) {
            SystemRoleMenuPO relation = new SystemRoleMenuPO();
            relation.setRoleId(roleId);
            relation.setMenuId(menuId);
            systemRoleMenuMapper.insert(relation);
        }
    }

    @Override
    public List<SystemPermissionPO> listPermissions(Long roleId) {
        requireRole(roleId);
        List<Long> permissionIds = systemRolePermissionMapper.lambdaQuery()
                .eq(SystemRolePermissionPO::getRoleId, roleId)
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
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        requireRole(roleId);
        List<Long> normalizedIds = normalizeIds(permissionIds);
        validatePermissionsExist(normalizedIds);
        systemRolePermissionMapper.delete(new LambdaQueryWrapper<SystemRolePermissionPO>()
                .eq(SystemRolePermissionPO::getRoleId, roleId));
        for (Long permissionId : normalizedIds) {
            SystemRolePermissionPO relation = new SystemRolePermissionPO();
            relation.setRoleId(roleId);
            relation.setPermissionId(permissionId);
            systemRolePermissionMapper.insert(relation);
        }
    }

    @Override
    public List<SystemOrgPO> listOrgs(Long roleId) {
        requireRole(roleId);
        List<Long> orgIds = systemRoleOrgMapper.lambdaQuery()
                .eq(SystemRoleOrgPO::getRoleId, roleId)
                .list()
                .stream()
                .map(SystemRoleOrgPO::getOrgId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (orgIds.isEmpty()) {
            return List.of();
        }
        return systemOrgMapper.selectList(new LambdaQueryWrapper<SystemOrgPO>()
                .in(SystemOrgPO::getId, orgIds)
                .orderByAsc(SystemOrgPO::getSortOrder));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignOrgs(Long roleId, List<Long> orgIds) {
        requireRole(roleId);
        List<Long> normalizedIds = normalizeIds(orgIds);
        validateOrgsExist(normalizedIds);
        systemRoleOrgMapper.delete(new LambdaQueryWrapper<SystemRoleOrgPO>()
                .eq(SystemRoleOrgPO::getRoleId, roleId));
        for (Long orgId : normalizedIds) {
            SystemRoleOrgPO relation = new SystemRoleOrgPO();
            relation.setRoleId(roleId);
            relation.setOrgId(orgId);
            systemRoleOrgMapper.insert(relation);
        }
    }

    private void validateOrgsExist(List<Long> orgIds) {
        if (orgIds.isEmpty()) {
            return;
        }
        List<SystemOrgPO> orgs = systemOrgMapper.selectList(
                new LambdaQueryWrapper<SystemOrgPO>()
                        .select(SystemOrgPO::getId)
                        .in(SystemOrgPO::getId, orgIds));
        if (orgs.size() != orgIds.size()) {
            throw AdminErrorCode.ORG_NOT_FOUND.toException();
        }
    }

    private void validateMenusExist(List<Long> menuIds) {
        if (menuIds.isEmpty()) {
            return;
        }
        List<SystemMenuPO> menus = systemMenuMapper.selectList(
                new LambdaQueryWrapper<SystemMenuPO>()
                        .select(SystemMenuPO::getId)
                        .in(SystemMenuPO::getId, menuIds));
        if (menus.size() != menuIds.size()) {
            throw AdminErrorCode.MENU_NOT_FOUND.toException();
        }
    }

    private void validatePermissionsExist(List<Long> permissionIds) {
        if (permissionIds.isEmpty()) {
            return;
        }
        List<SystemPermissionPO> permissions = systemPermissionMapper.selectList(
                new LambdaQueryWrapper<SystemPermissionPO>()
                        .select(SystemPermissionPO::getId)
                        .in(SystemPermissionPO::getId, permissionIds));
        if (permissions.size() != permissionIds.size()) {
            throw AdminErrorCode.PERMISSION_NOT_FOUND.toException();
        }
    }

    private void requireRole(Long roleId) {
        if (roleId == null || getById(roleId) == null) {
            throw AdminErrorCode.ROLE_NOT_FOUND.toException();
        }
    }

    @Override
    public List<SystemRolePO> listAll() {
        return lambdaQuery().orderByAsc(SystemRolePO::getSortOrder).list();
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

    private boolean roleCodeExists(String roleCode, Long excludeId) {
        return lambdaQuery()
                .eq(SystemRolePO::getRoleCode, roleCode)
                .ne(excludeId != null, SystemRolePO::getId, excludeId)
                .last("LIMIT 1")
                .oneOpt()
                .isPresent();
    }
}

package com.lcsk42.biz.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.admin.common.exception.AdminErrorCode;
import com.lcsk42.biz.admin.mapper.SystemOrgMapper;
import com.lcsk42.biz.admin.mapper.SystemRoleOrgMapper;
import com.lcsk42.biz.admin.model.dto.SystemOrgDTO;
import com.lcsk42.biz.admin.model.po.SystemOrgPO;
import com.lcsk42.biz.admin.model.po.SystemRoleOrgPO;
import com.lcsk42.biz.admin.service.SystemOrgService;
import com.lcsk42.biz.admin.support.DataScopeResolver;
import com.lcsk42.biz.admin.support.DataScopeResult;
import com.lcsk42.biz.admin.util.PageUtils;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SystemOrgServiceImpl extends ServiceImpl<SystemOrgMapper, SystemOrgPO>
        implements SystemOrgService {

    private final SystemRoleOrgMapper systemRoleOrgMapper;

    private final DataScopeResolver dataScopeResolver;

    @Override
    public Page<SystemOrgPO> page(SystemOrgDTO systemOrgDTO) {
        DataScopeResult dataScope = dataScopeResolver.resolveCurrent();
        if (!dataScope.all() && dataScope.orgIds().isEmpty()) {
            return new Page<>(PageUtils.current(systemOrgDTO), PageUtils.size(systemOrgDTO), 0);
        }
        var query = lambdaQuery()
                .eq(systemOrgDTO.getParentId() != null, SystemOrgPO::getParentId,
                        systemOrgDTO.getParentId())
                .eq(systemOrgDTO.getOrgCode() != null, SystemOrgPO::getOrgCode,
                        systemOrgDTO.getOrgCode())
                .like(StringUtils.isNotBlank(systemOrgDTO.getOrgName()), SystemOrgPO::getOrgName,
                        systemOrgDTO.getOrgName())
                .orderByAsc(SystemOrgPO::getSortOrder);
        if (!dataScope.all()) {
            query.in(SystemOrgPO::getId, dataScope.orgIds());
        }
        return query
                .page(new Page<>(PageUtils.current(systemOrgDTO), PageUtils.size(systemOrgDTO)));
    }

    @Override
    public SystemOrgPO create(SystemOrgPO systemOrgPO) {
        systemOrgPO.setId(null);
        if (systemOrgPO.getParentId() == null) {
            systemOrgPO.setParentId(0L);
        }
        validateParent(systemOrgPO.getParentId(), null);
        assertOrgAccessible(systemOrgPO.getParentId());
        save(systemOrgPO);
        return getById(systemOrgPO.getId());
    }

    @Override
    public SystemOrgPO update(SystemOrgPO systemOrgPO) {
        if (systemOrgPO.getId() == null) {
            throw AdminErrorCode.ID_REQUIRED.toException();
        }
        if (getById(systemOrgPO.getId()) == null) {
            throw AdminErrorCode.ORG_NOT_FOUND.toException();
        }
        assertOrgAccessible(systemOrgPO.getId());
        if (systemOrgPO.getParentId() != null) {
            validateParent(systemOrgPO.getParentId(), systemOrgPO.getId());
            assertOrgAccessible(systemOrgPO.getParentId());
        }
        updateById(systemOrgPO);
        return getById(systemOrgPO.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Long id) {
        if (getById(id) == null) {
            throw AdminErrorCode.ORG_NOT_FOUND.toException();
        }
        assertOrgAccessible(id);
        systemRoleOrgMapper.delete(new LambdaQueryWrapper<SystemRoleOrgPO>()
                .eq(SystemRoleOrgPO::getOrgId, id));
        return removeById(id);
    }

    @Override
    public void assertOrgAccessible(Long orgId) {
        DataScopeResult dataScope = dataScopeResolver.resolveCurrent();
        if (dataScope.all()) {
            return;
        }
        if (orgId != null && dataScope.orgIds().contains(orgId)) {
            return;
        }
        throw AdminErrorCode.ACCESS_DENIED.toException();
    }

    @Override
    public List<SystemOrgPO> listAllInDataScope() {
        DataScopeResult dataScope = dataScopeResolver.resolveCurrent();
        if (!dataScope.all() && dataScope.orgIds().isEmpty()) {
            return List.of();
        }
        var query = lambdaQuery().orderByAsc(SystemOrgPO::getSortOrder);
        if (!dataScope.all()) {
            query.in(SystemOrgPO::getId, dataScope.orgIds());
        }
        return query.list();
    }

    private void validateParent(Long parentId, Long currentId) {
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (Objects.equals(parentId, currentId) || getById(parentId) == null) {
            throw AdminErrorCode.ORG_PARENT_INVALID.toException();
        }
        if (currentId == null) {
            return;
        }
        List<SystemOrgPO> allOrgs = baseMapper.selectList(new LambdaQueryWrapper<SystemOrgPO>()
                .select(SystemOrgPO::getId, SystemOrgPO::getParentId));
        Map<Long, Long> parentMap = new HashMap<>();
        for (SystemOrgPO org : allOrgs) {
            parentMap.put(org.getId(), org.getParentId());
        }
        Long cursor = parentId;
        Set<Long> visited = new HashSet<>();
        while (cursor != null && cursor != 0L && visited.add(cursor)) {
            if (cursor.equals(currentId)) {
                throw AdminErrorCode.ORG_PARENT_INVALID.toException();
            }
            cursor = parentMap.get(cursor);
        }
    }
}

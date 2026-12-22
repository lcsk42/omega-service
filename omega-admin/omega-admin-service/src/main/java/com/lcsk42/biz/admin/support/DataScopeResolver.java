package com.lcsk42.biz.admin.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lcsk42.biz.admin.common.enums.DataScopeEnum;
import com.lcsk42.biz.admin.mapper.SystemOrgMapper;
import com.lcsk42.biz.admin.mapper.SystemRoleMapper;
import com.lcsk42.biz.admin.mapper.SystemRoleOrgMapper;
import com.lcsk42.biz.admin.mapper.SystemUserMapper;
import com.lcsk42.biz.admin.mapper.SystemUserRoleMapper;
import com.lcsk42.biz.admin.model.po.SystemOrgPO;
import com.lcsk42.biz.admin.model.po.SystemRoleOrgPO;
import com.lcsk42.biz.admin.model.po.SystemRolePO;
import com.lcsk42.biz.admin.model.po.SystemUserPO;
import com.lcsk42.biz.admin.model.po.SystemUserRolePO;
import com.lcsk42.frameworks.starter.common.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataScopeResolver {

    private final SystemUserRoleMapper systemUserRoleMapper;

    private final SystemRoleMapper systemRoleMapper;

    private final SystemRoleOrgMapper systemRoleOrgMapper;

    private final SystemOrgMapper systemOrgMapper;

    private final SystemUserMapper systemUserMapper;

    public DataScopeResult resolveCurrent() {
        return resolve(UserContext.getUserId());
    }

    public DataScopeResult resolve(Long userId) {
        if (userId == null) {
            return DataScopeResult.EMPTY;
        }
        SystemUserPO currentUser = systemUserMapper.selectById(userId);
        if (currentUser == null) {
            return new DataScopeResult(false, Set.of(), Set.of(userId), Set.of());
        }
        List<Long> roleIds = systemUserRoleMapper.lambdaQuery()
                .eq(SystemUserRolePO::getUserId, userId)
                .list()
                .stream()
                .map(SystemUserRolePO::getRoleId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        List<SystemRolePO> roles = roleIds.isEmpty() ? List.of()
                : systemRoleMapper.selectList(new LambdaQueryWrapper<SystemRolePO>()
                        .in(SystemRolePO::getId, roleIds));
        if (roles.stream().anyMatch(role -> role.getDataScope() == DataScopeEnum.ALL)) {
            return DataScopeResult.ALL;
        }

        Long ownOrgId = currentUser.getOrgId();
        Set<Long> userOrgIds = new LinkedHashSet<>();
        Set<Long> orgIds = new LinkedHashSet<>();
        if (ownOrgId != null) {
            orgIds.add(ownOrgId);
        }
        for (SystemRolePO role : roles) {
            if (role.getDataScope() == null) {
                continue;
            }
            switch (role.getDataScope()) {
                case ORG -> {
                    if (ownOrgId != null) {
                        userOrgIds.add(ownOrgId);
                        orgIds.add(ownOrgId);
                    }
                }
                case ORG_SUB -> {
                    if (ownOrgId != null) {
                        Set<Long> subtree = orgSubtree(ownOrgId);
                        userOrgIds.addAll(subtree);
                        orgIds.addAll(subtree);
                    }
                }
                case CUSTOM -> {
                    List<Long> customOrgIds = systemRoleOrgMapper.lambdaQuery()
                            .eq(SystemRoleOrgPO::getRoleId, role.getId())
                            .list()
                            .stream()
                            .map(SystemRoleOrgPO::getOrgId)
                            .filter(Objects::nonNull)
                            .distinct()
                            .toList();
                    userOrgIds.addAll(customOrgIds);
                    orgIds.addAll(customOrgIds);
                }
                case SELF -> {
                    // 仅允许查看本人，组织列表中保留当前用户所属组织
                }
                case ALL -> {
                    // 已在上方处理
                }
            }
        }
        return new DataScopeResult(
                false,
                Set.copyOf(userOrgIds),
                Set.of(userId),
                Set.copyOf(orgIds));
    }

    private Set<Long> orgSubtree(Long rootOrgId) {
        List<SystemOrgPO> allOrgs = systemOrgMapper.selectList(
                new LambdaQueryWrapper<SystemOrgPO>()
                        .select(SystemOrgPO::getId, SystemOrgPO::getParentId));
        Map<Long, List<Long>> childrenMap = new HashMap<>();
        for (SystemOrgPO org : allOrgs) {
            if (org.getParentId() != null) {
                childrenMap.computeIfAbsent(org.getParentId(), key -> new ArrayList<>())
                        .add(org.getId());
            }
        }
        Set<Long> result = new LinkedHashSet<>();
        Deque<Long> stack = new ArrayDeque<>();
        stack.push(rootOrgId);
        while (!stack.isEmpty()) {
            Long currentId = stack.pop();
            if (!result.add(currentId)) {
                continue;
            }
            for (Long childId : childrenMap.getOrDefault(currentId, List.of())) {
                if (!result.contains(childId)) {
                    stack.push(childId);
                }
            }
        }
        return result;
    }
}

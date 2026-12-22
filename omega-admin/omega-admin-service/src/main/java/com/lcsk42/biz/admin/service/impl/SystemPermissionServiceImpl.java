package com.lcsk42.biz.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.admin.common.exception.AdminErrorCode;
import com.lcsk42.biz.admin.mapper.SystemPermissionMapper;
import com.lcsk42.biz.admin.mapper.SystemRolePermissionMapper;
import com.lcsk42.biz.admin.model.dto.SystemPermissionDTO;
import com.lcsk42.biz.admin.model.po.SystemPermissionPO;
import com.lcsk42.biz.admin.model.po.SystemRolePermissionPO;
import com.lcsk42.biz.admin.service.SystemPermissionService;
import com.lcsk42.biz.admin.util.PageUtils;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SystemPermissionServiceImpl
        extends ServiceImpl<SystemPermissionMapper, SystemPermissionPO>
        implements SystemPermissionService {

    private final SystemRolePermissionMapper systemRolePermissionMapper;

    @Override
    public Page<SystemPermissionPO> page(SystemPermissionDTO systemPermissionDTO) {
        return lambdaQuery()
                .like(StringUtils.isNotBlank(systemPermissionDTO.getPermissionCode()),
                        SystemPermissionPO::getPermissionCode,
                        systemPermissionDTO.getPermissionCode())
                .like(StringUtils.isNotBlank(systemPermissionDTO.getPermissionName()),
                        SystemPermissionPO::getPermissionName,
                        systemPermissionDTO.getPermissionName())
                .eq(systemPermissionDTO.getPermissionType() != null,
                        SystemPermissionPO::getPermissionType,
                        systemPermissionDTO.getPermissionType())
                .eq(systemPermissionDTO.getMenuId() != null, SystemPermissionPO::getMenuId,
                        systemPermissionDTO.getMenuId())
                .orderByAsc(SystemPermissionPO::getSortOrder)
                .page(new Page<>(PageUtils.current(systemPermissionDTO),
                        PageUtils.size(systemPermissionDTO)));
    }

    @Override
    public SystemPermissionPO create(SystemPermissionPO systemPermissionPO) {
        if (permissionCodeExists(systemPermissionPO.getPermissionCode(), null)) {
            throw AdminErrorCode.PERMISSION_CODE_EXISTS.toException();
        }
        systemPermissionPO.setId(null);
        save(systemPermissionPO);
        return getById(systemPermissionPO.getId());
    }

    @Override
    public SystemPermissionPO update(SystemPermissionPO systemPermissionPO) {
        if (systemPermissionPO.getId() == null) {
            throw AdminErrorCode.ID_REQUIRED.toException();
        }
        if (getById(systemPermissionPO.getId()) == null) {
            throw AdminErrorCode.PERMISSION_NOT_FOUND.toException();
        }
        if (StringUtils.isNotBlank(systemPermissionPO.getPermissionCode())
                && permissionCodeExists(systemPermissionPO.getPermissionCode(),
                        systemPermissionPO.getId())) {
            throw AdminErrorCode.PERMISSION_CODE_EXISTS.toException();
        }
        updateById(systemPermissionPO);
        return getById(systemPermissionPO.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Long id) {
        if (getById(id) == null) {
            throw AdminErrorCode.PERMISSION_NOT_FOUND.toException();
        }
        systemRolePermissionMapper.delete(new LambdaQueryWrapper<SystemRolePermissionPO>()
                .eq(SystemRolePermissionPO::getPermissionId, id));
        return removeById(id);
    }

    @Override
    public List<SystemPermissionPO> listAll() {
        return lambdaQuery().orderByAsc(SystemPermissionPO::getSortOrder).list();
    }

    private boolean permissionCodeExists(String permissionCode, Long excludeId) {
        return lambdaQuery()
                .eq(SystemPermissionPO::getPermissionCode, permissionCode)
                .ne(excludeId != null, SystemPermissionPO::getId, excludeId)
                .last("LIMIT 1")
                .oneOpt()
                .isPresent();
    }
}

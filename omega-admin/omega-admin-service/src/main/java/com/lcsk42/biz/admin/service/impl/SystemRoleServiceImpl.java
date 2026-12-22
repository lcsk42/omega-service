package com.lcsk42.biz.admin.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.admin.common.exception.AdminErrorCode;
import com.lcsk42.biz.admin.mapper.SystemRoleMapper;
import com.lcsk42.biz.admin.model.dto.SystemRoleDTO;
import com.lcsk42.biz.admin.model.po.SystemRolePO;
import com.lcsk42.biz.admin.service.SystemRoleService;
import com.lcsk42.biz.admin.util.PageUtils;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class SystemRoleServiceImpl extends ServiceImpl<SystemRoleMapper, SystemRolePO>
        implements SystemRoleService {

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
    public boolean delete(Long id) {
        if (getById(id) == null) {
            throw AdminErrorCode.ROLE_NOT_FOUND.toException();
        }
        return removeById(id);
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

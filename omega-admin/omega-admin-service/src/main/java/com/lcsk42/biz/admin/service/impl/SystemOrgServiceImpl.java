package com.lcsk42.biz.admin.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.admin.common.exception.AdminErrorCode;
import com.lcsk42.biz.admin.mapper.SystemOrgMapper;
import com.lcsk42.biz.admin.model.dto.SystemOrgDTO;
import com.lcsk42.biz.admin.model.po.SystemOrgPO;
import com.lcsk42.biz.admin.service.SystemOrgService;
import com.lcsk42.biz.admin.util.PageUtils;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class SystemOrgServiceImpl extends ServiceImpl<SystemOrgMapper, SystemOrgPO>
        implements SystemOrgService {

    @Override
    public Page<SystemOrgPO> page(SystemOrgDTO systemOrgDTO) {
        return lambdaQuery()
                .eq(systemOrgDTO.getOrgCode() != null, SystemOrgPO::getOrgCode,
                        systemOrgDTO.getOrgCode())
                .like(StringUtils.isNotBlank(systemOrgDTO.getOrgName()), SystemOrgPO::getOrgName,
                        systemOrgDTO.getOrgName())
                .orderByAsc(SystemOrgPO::getSortOrder)
                .page(new Page<>(PageUtils.current(systemOrgDTO), PageUtils.size(systemOrgDTO)));
    }

    @Override
    public SystemOrgPO create(SystemOrgPO systemOrgPO) {
        systemOrgPO.setId(null);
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
        updateById(systemOrgPO);
        return getById(systemOrgPO.getId());
    }

    @Override
    public boolean delete(Long id) {
        if (getById(id) == null) {
            throw AdminErrorCode.ORG_NOT_FOUND.toException();
        }
        return removeById(id);
    }
}

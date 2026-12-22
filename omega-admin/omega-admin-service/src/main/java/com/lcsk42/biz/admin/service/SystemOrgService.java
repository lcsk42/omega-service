package com.lcsk42.biz.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.admin.model.dto.SystemOrgDTO;
import com.lcsk42.biz.admin.model.po.SystemOrgPO;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.IService;

import java.util.List;

public interface SystemOrgService extends IService<SystemOrgPO> {

    Page<SystemOrgPO> page(SystemOrgDTO systemOrgDTO);

    SystemOrgPO create(SystemOrgPO systemOrgPO);

    SystemOrgPO update(SystemOrgPO systemOrgPO);

    boolean delete(Long id);

    void assertOrgAccessible(Long orgId);

    List<SystemOrgPO> listAllInDataScope();
}

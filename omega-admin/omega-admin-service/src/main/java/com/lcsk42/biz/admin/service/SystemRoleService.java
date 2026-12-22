package com.lcsk42.biz.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.admin.model.dto.SystemRoleDTO;
import com.lcsk42.biz.admin.model.po.SystemRolePO;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.IService;

public interface SystemRoleService extends IService<SystemRolePO> {

    Page<SystemRolePO> page(SystemRoleDTO systemRoleDTO);

    SystemRolePO create(SystemRolePO systemRolePO);

    SystemRolePO update(SystemRolePO systemRolePO);

    boolean delete(Long id);
}

package com.lcsk42.biz.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.admin.model.dto.SystemPermissionDTO;
import com.lcsk42.biz.admin.model.po.SystemPermissionPO;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.IService;

import java.util.List;

public interface SystemPermissionService extends IService<SystemPermissionPO> {

    Page<SystemPermissionPO> page(SystemPermissionDTO systemPermissionDTO);

    SystemPermissionPO create(SystemPermissionPO systemPermissionPO);

    SystemPermissionPO update(SystemPermissionPO systemPermissionPO);

    boolean delete(Long id);

    List<SystemPermissionPO> listAll();
}

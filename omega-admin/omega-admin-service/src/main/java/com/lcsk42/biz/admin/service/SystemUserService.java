package com.lcsk42.biz.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.admin.model.dto.SystemUserQueryDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserSaveDTO;
import com.lcsk42.biz.admin.model.po.SystemUserPO;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.IService;

import java.util.Optional;

public interface SystemUserService extends IService<SystemUserPO> {
    Optional<SystemUserPO> getByUsernameOrEmailOrMobile(String usernameOrEmailOrMobile);

    Page<SystemUserPO> page(SystemUserQueryDTO systemUserQueryDTO);

    SystemUserPO create(SystemUserSaveDTO systemUserSaveDTO);

    SystemUserPO update(SystemUserSaveDTO systemUserSaveDTO);

    boolean delete(Long id);
}

package com.lcsk42.biz.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.admin.model.dto.SystemRoleDTO;
import com.lcsk42.biz.admin.model.po.SystemMenuPO;
import com.lcsk42.biz.admin.model.po.SystemOrgPO;
import com.lcsk42.biz.admin.model.po.SystemPermissionPO;
import com.lcsk42.biz.admin.model.po.SystemRolePO;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.IService;

import java.util.List;

public interface SystemRoleService extends IService<SystemRolePO> {

    Page<SystemRolePO> page(SystemRoleDTO systemRoleDTO);

    SystemRolePO create(SystemRolePO systemRolePO);

    SystemRolePO update(SystemRolePO systemRolePO);

    boolean delete(Long id);

    List<SystemMenuPO> listMenus(Long roleId);

    void assignMenus(Long roleId, List<Long> menuIds);

    List<SystemPermissionPO> listPermissions(Long roleId);

    void assignPermissions(Long roleId, List<Long> permissionIds);

    List<SystemOrgPO> listOrgs(Long roleId);

    void assignOrgs(Long roleId, List<Long> orgIds);

    List<SystemRolePO> listAll();
}

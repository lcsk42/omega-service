package com.lcsk42.biz.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.admin.model.dto.SystemUserProfileDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserQueryDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserRegisterDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserSaveDTO;
import com.lcsk42.biz.admin.model.po.SystemMenuPO;
import com.lcsk42.biz.admin.model.po.SystemPermissionPO;
import com.lcsk42.biz.admin.model.po.SystemRolePO;
import com.lcsk42.biz.admin.model.po.SystemUserPO;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.IService;

import java.util.List;
import java.util.Optional;

public interface SystemUserService extends IService<SystemUserPO> {
    Optional<SystemUserPO> getByUsernameOrEmailOrMobile(String usernameOrEmailOrMobile);

    Page<SystemUserPO> page(SystemUserQueryDTO systemUserQueryDTO);

    SystemUserPO create(SystemUserSaveDTO systemUserSaveDTO);

    SystemUserPO update(SystemUserSaveDTO systemUserSaveDTO);

    boolean delete(Long id);

    void resetPassword(Long id, String password);

    List<SystemRolePO> listRoles(Long userId);

    void assignRoles(Long userId, List<Long> roleIds);

    List<SystemMenuPO> listMenus(Long userId);

    List<SystemPermissionPO> listPermissions(Long userId);

    void assertUserAccessible(Long userId);

    List<String> listRoleCodes(Long userId);

    List<String> listPermissionCodes(Long userId);

    SystemUserPO register(SystemUserRegisterDTO systemUserRegisterDTO);

    SystemUserPO updateProfile(Long userId, SystemUserProfileDTO systemUserProfileDTO);

    void changePassword(Long userId, String oldPassword, String newPassword);

    SystemUserPO updateStatus(Long id, Boolean disabled);
}

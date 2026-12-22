package com.lcsk42.biz.admin.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.admin.common.exception.AdminErrorCode;
import com.lcsk42.biz.admin.mapper.SystemUserMapper;
import com.lcsk42.biz.admin.model.dto.SystemUserQueryDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserSaveDTO;
import com.lcsk42.biz.admin.model.po.SystemUserPO;
import com.lcsk42.biz.admin.service.SystemUserService;
import com.lcsk42.biz.admin.util.PageUtils;
import com.lcsk42.biz.admin.util.PasswordUtil;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class SystemUserServiceImpl extends ServiceImpl<SystemUserMapper, SystemUserPO>
        implements SystemUserService {
    @Override
    public Optional<SystemUserPO> getByUsernameOrEmailOrMobile(String usernameOrMailOrPhone) {
        if (StringUtils.isBlank(usernameOrMailOrPhone)) {
            return Optional.empty();
        }
        String value = usernameOrMailOrPhone.trim();
        return lambdaQuery()
                .and(wrapper -> wrapper.eq(SystemUserPO::getUsername, value)
                        .or().eq(SystemUserPO::getEmail, value)
                        .or().eq(SystemUserPO::getMobile, value))
                .last("LIMIT 1")
                .oneOpt();
    }

    @Override
    public Page<SystemUserPO> page(SystemUserQueryDTO systemUserQueryDTO) {
        return lambdaQuery()
                .eq(systemUserQueryDTO.getOrgId() != null, SystemUserPO::getOrgId,
                        systemUserQueryDTO.getOrgId())
                .like(StringUtils.isNotBlank(systemUserQueryDTO.getUsername()),
                        SystemUserPO::getUsername, systemUserQueryDTO.getUsername())
                .like(StringUtils.isNotBlank(systemUserQueryDTO.getEmail()), SystemUserPO::getEmail,
                        systemUserQueryDTO.getEmail())
                .like(StringUtils.isNotBlank(systemUserQueryDTO.getMobile()),
                        SystemUserPO::getMobile,
                        systemUserQueryDTO.getMobile())
                .eq(systemUserQueryDTO.getGender() != null, SystemUserPO::getGender,
                        systemUserQueryDTO.getGender())
                .eq(systemUserQueryDTO.getDisabled() != null, SystemUserPO::getDisabled,
                        systemUserQueryDTO.getDisabled())
                .orderByDesc(SystemUserPO::getCreateTime)
                .page(new Page<>(PageUtils.current(systemUserQueryDTO),
                        PageUtils.size(systemUserQueryDTO)));
    }

    @Override
    public SystemUserPO create(SystemUserSaveDTO systemUserSaveDTO) {
        validatePassword(systemUserSaveDTO.getPassword(), true);
        if (usernameExists(systemUserSaveDTO.getUsername(), null)) {
            throw AdminErrorCode.USERNAME_EXISTS.toException();
        }
        SystemUserPO systemUserPO = new SystemUserPO();
        applyUserFields(systemUserPO, systemUserSaveDTO);
        String salt = PasswordUtil.generateSalt();
        systemUserPO.setSalt(salt);
        systemUserPO.setPassword(PasswordUtil.hashPassword(systemUserSaveDTO.getPassword(), salt));
        systemUserPO.setLastPasswordUpdateTime(LocalDateTime.now());
        save(systemUserPO);
        return getById(systemUserPO.getId());
    }

    @Override
    public SystemUserPO update(SystemUserSaveDTO systemUserSaveDTO) {
        if (systemUserSaveDTO.getId() == null) {
            throw AdminErrorCode.ID_REQUIRED.toException();
        }
        SystemUserPO existing = getById(systemUserSaveDTO.getId());
        if (existing == null) {
            throw AdminErrorCode.USER_NOT_FOUND.toException();
        }
        if (StringUtils.isNotBlank(systemUserSaveDTO.getUsername())
                && usernameExists(systemUserSaveDTO.getUsername(), systemUserSaveDTO.getId())) {
            throw AdminErrorCode.USERNAME_EXISTS.toException();
        }
        applyUserFields(existing, systemUserSaveDTO);
        if (StringUtils.isNotBlank(systemUserSaveDTO.getPassword())) {
            validatePassword(systemUserSaveDTO.getPassword(), true);
            String salt = PasswordUtil.generateSalt();
            existing.setSalt(salt);
            existing.setPassword(
                    PasswordUtil.hashPassword(systemUserSaveDTO.getPassword(), salt));
            existing.setLastPasswordUpdateTime(LocalDateTime.now());
        }
        updateById(existing);
        return getById(systemUserSaveDTO.getId());
    }

    @Override
    public boolean delete(Long id) {
        SystemUserPO existing = getById(id);
        if (existing == null) {
            throw AdminErrorCode.USER_NOT_FOUND.toException();
        }
        if (Boolean.TRUE.equals(existing.getInternal())) {
            throw AdminErrorCode.INTERNAL_USER_PROTECTED.toException();
        }
        return removeById(id);
    }

    private void applyUserFields(SystemUserPO po, SystemUserSaveDTO dto) {
        po.setOrgId(dto.getOrgId());
        po.setUsername(dto.getUsername());
        po.setEmail(dto.getEmail());
        po.setMobile(dto.getMobile());
        po.setGender(dto.getGender());
        po.setAvatar(dto.getAvatar());
        po.setInternal(dto.getInternal());
        po.setDisabled(dto.getDisabled());
    }

    private void validatePassword(String password, boolean required) {
        if (StringUtils.isBlank(password)) {
            if (!required) {
                return;
            }
            throw AdminErrorCode.PASSWORD_INVALID.toException();
        }
        if (password.length() < 8) {
            throw AdminErrorCode.PASSWORD_INVALID.toException();
        }
    }

    private boolean usernameExists(String username, Long excludeId) {
        return lambdaQuery()
                .eq(SystemUserPO::getUsername, username)
                .ne(excludeId != null, SystemUserPO::getId, excludeId)
                .last("LIMIT 1")
                .oneOpt()
                .isPresent();
    }
}

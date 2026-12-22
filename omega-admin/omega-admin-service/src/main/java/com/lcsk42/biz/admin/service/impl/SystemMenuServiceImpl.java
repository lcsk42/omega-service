package com.lcsk42.biz.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.admin.common.exception.AdminErrorCode;
import com.lcsk42.biz.admin.mapper.SystemMenuMapper;
import com.lcsk42.biz.admin.mapper.SystemRoleMenuMapper;
import com.lcsk42.biz.admin.model.dto.SystemMenuDTO;
import com.lcsk42.biz.admin.model.po.SystemMenuPO;
import com.lcsk42.biz.admin.model.po.SystemRoleMenuPO;
import com.lcsk42.biz.admin.service.SystemMenuService;
import com.lcsk42.biz.admin.util.PageUtils;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class SystemMenuServiceImpl extends ServiceImpl<SystemMenuMapper, SystemMenuPO>
        implements SystemMenuService {

    private final SystemRoleMenuMapper systemRoleMenuMapper;

    @Override
    public Page<SystemMenuPO> page(SystemMenuDTO systemMenuDTO) {
        return lambdaQuery()
                .eq(systemMenuDTO.getParentId() != null, SystemMenuPO::getParentId,
                        systemMenuDTO.getParentId())
                .like(StringUtils.isNotBlank(systemMenuDTO.getMenuName()),
                        SystemMenuPO::getMenuName, systemMenuDTO.getMenuName())
                .like(StringUtils.isNotBlank(systemMenuDTO.getPath()), SystemMenuPO::getPath,
                        systemMenuDTO.getPath())
                .eq(Objects.nonNull(systemMenuDTO.getVisible()), SystemMenuPO::getVisible,
                        systemMenuDTO.getVisible())
                .eq(Objects.nonNull(systemMenuDTO.getFrame()), SystemMenuPO::getFrame,
                        systemMenuDTO.getFrame())
                .eq(Objects.nonNull(systemMenuDTO.getCache()), SystemMenuPO::getCache,
                        systemMenuDTO.getCache())
                .orderByAsc(SystemMenuPO::getSortOrder)
                .page(new Page<>(PageUtils.current(systemMenuDTO), PageUtils.size(systemMenuDTO)));
    }

    @Override
    public SystemMenuPO create(SystemMenuPO systemMenuPO) {
        systemMenuPO.setId(null);
        save(systemMenuPO);
        return getById(systemMenuPO.getId());
    }

    @Override
    public SystemMenuPO update(SystemMenuPO systemMenuPO) {
        if (systemMenuPO.getId() == null) {
            throw AdminErrorCode.ID_REQUIRED.toException();
        }
        if (getById(systemMenuPO.getId()) == null) {
            throw AdminErrorCode.MENU_NOT_FOUND.toException();
        }
        updateById(systemMenuPO);
        return getById(systemMenuPO.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Long id) {
        if (getById(id) == null) {
            throw AdminErrorCode.MENU_NOT_FOUND.toException();
        }
        systemRoleMenuMapper.delete(new LambdaQueryWrapper<SystemRoleMenuPO>()
                .eq(SystemRoleMenuPO::getMenuId, id));
        return removeById(id);
    }

    @Override
    public List<SystemMenuPO> listAllOrdered() {
        return lambdaQuery().orderByAsc(SystemMenuPO::getSortOrder).list();
    }
}

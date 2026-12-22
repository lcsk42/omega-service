package com.lcsk42.biz.admin.model.convert;

import com.lcsk42.biz.admin.model.dto.SystemRoleDTO;
import com.lcsk42.biz.admin.model.po.SystemRolePO;
import com.lcsk42.biz.admin.model.vo.SystemRoleVO;
import com.lcsk42.frameworks.starter.common.convert.TriConverter;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SystemRoleConverter
        extends TriConverter<SystemRolePO, SystemRoleDTO, SystemRoleVO> {
    SystemRoleConverter INSTANCE = Mappers.getMapper(SystemRoleConverter.class);
}

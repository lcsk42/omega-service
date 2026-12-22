package com.lcsk42.biz.admin.model.convert;

import com.lcsk42.biz.admin.model.dto.SystemPermissionDTO;
import com.lcsk42.biz.admin.model.po.SystemPermissionPO;
import com.lcsk42.biz.admin.model.vo.SystemPermissionVO;
import com.lcsk42.frameworks.starter.common.convert.TriConverter;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SystemPermissionConverter
        extends TriConverter<SystemPermissionPO, SystemPermissionDTO, SystemPermissionVO> {
    SystemPermissionConverter INSTANCE = Mappers.getMapper(SystemPermissionConverter.class);
}

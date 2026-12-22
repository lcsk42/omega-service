package com.lcsk42.biz.admin.model.convert;

import com.lcsk42.biz.admin.model.dto.SystemOrgDTO;
import com.lcsk42.biz.admin.model.po.SystemOrgPO;
import com.lcsk42.biz.admin.model.vo.SystemOrgVO;
import com.lcsk42.frameworks.starter.common.convert.TriConverter;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SystemOrgConverter extends TriConverter<SystemOrgPO, SystemOrgDTO, SystemOrgVO> {
    SystemOrgConverter INSTANCE = Mappers.getMapper(SystemOrgConverter.class);
}

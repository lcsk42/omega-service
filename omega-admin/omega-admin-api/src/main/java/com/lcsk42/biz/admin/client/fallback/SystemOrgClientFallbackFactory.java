package com.lcsk42.biz.admin.client.fallback;

import com.lcsk42.biz.admin.client.SystemOrgClient;
import com.lcsk42.biz.admin.model.dto.SystemOrgDTO;
import com.lcsk42.biz.admin.model.vo.SystemOrgVO;
import com.lcsk42.frameworks.starter.convention.errorcode.BaseErrorCode;
import com.lcsk42.frameworks.starter.convention.model.response.PageResult;
import org.springframework.cloud.openfeign.FallbackFactory;

import java.util.List;

public class SystemOrgClientFallbackFactory implements FallbackFactory<SystemOrgClient> {

    @Override
    public SystemOrgClient create(Throwable cause) {
        return new SystemOrgClient() {
            @Override
            public PageResult<SystemOrgVO> page(SystemOrgDTO systemOrgDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public List<SystemOrgVO> tree() {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemOrgVO get(Long id) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemOrgVO create(SystemOrgDTO systemOrgDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemOrgVO update(SystemOrgDTO systemOrgDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public Boolean delete(Long id) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }
        };
    }
}

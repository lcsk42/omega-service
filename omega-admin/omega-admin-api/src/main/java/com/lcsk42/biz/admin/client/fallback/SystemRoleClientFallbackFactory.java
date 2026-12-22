package com.lcsk42.biz.admin.client.fallback;

import com.lcsk42.biz.admin.client.SystemRoleClient;
import com.lcsk42.biz.admin.model.dto.SystemRoleDTO;
import com.lcsk42.biz.admin.model.vo.SystemRoleVO;
import com.lcsk42.frameworks.starter.convention.errorcode.BaseErrorCode;
import com.lcsk42.frameworks.starter.convention.model.response.PageResult;
import org.springframework.cloud.openfeign.FallbackFactory;

public class SystemRoleClientFallbackFactory implements FallbackFactory<SystemRoleClient> {

    @Override
    public SystemRoleClient create(Throwable cause) {
        return new SystemRoleClient() {
            @Override
            public PageResult<SystemRoleVO> page(SystemRoleDTO systemRoleDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemRoleVO get(Long id) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemRoleVO create(SystemRoleDTO systemRoleDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemRoleVO update(SystemRoleDTO systemRoleDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public Boolean delete(Long id) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }
        };
    }
}

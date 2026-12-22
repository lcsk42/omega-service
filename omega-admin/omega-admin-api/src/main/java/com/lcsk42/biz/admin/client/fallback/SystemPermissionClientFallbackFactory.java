package com.lcsk42.biz.admin.client.fallback;

import com.lcsk42.biz.admin.client.SystemPermissionClient;
import com.lcsk42.biz.admin.model.dto.SystemPermissionDTO;
import com.lcsk42.biz.admin.model.vo.SystemPermissionVO;
import com.lcsk42.frameworks.starter.convention.errorcode.BaseErrorCode;
import com.lcsk42.frameworks.starter.convention.model.response.PageResult;
import org.springframework.cloud.openfeign.FallbackFactory;

import java.util.List;

public class SystemPermissionClientFallbackFactory
        implements FallbackFactory<SystemPermissionClient> {

    @Override
    public SystemPermissionClient create(Throwable cause) {
        return new SystemPermissionClient() {
            @Override
            public PageResult<SystemPermissionVO> page(
                    SystemPermissionDTO systemPermissionDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public List<SystemPermissionVO> all() {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemPermissionVO get(Long id) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemPermissionVO create(SystemPermissionDTO systemPermissionDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemPermissionVO update(SystemPermissionDTO systemPermissionDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public Boolean delete(Long id) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }
        };
    }
}

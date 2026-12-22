package com.lcsk42.biz.admin.client.fallback;

import com.lcsk42.biz.admin.client.SystemUserClient;
import com.lcsk42.biz.admin.model.dto.SystemUserQueryDTO;
import com.lcsk42.biz.admin.model.dto.SystemUserSaveDTO;
import com.lcsk42.biz.admin.model.vo.SystemUserAuthVO;
import com.lcsk42.biz.admin.model.vo.SystemUserVO;
import com.lcsk42.frameworks.starter.convention.errorcode.BaseErrorCode;
import com.lcsk42.frameworks.starter.convention.model.response.PageResult;
import org.springframework.cloud.openfeign.FallbackFactory;

public class SystemUserClientFallbackFactory implements FallbackFactory<SystemUserClient> {

    @Override
    public SystemUserClient create(Throwable cause) {
        return new SystemUserClient() {
            @Override
            public PageResult<SystemUserVO> page(SystemUserQueryDTO systemUserQueryDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemUserVO getByUsernameOrEmailOrMobile(String usernameOrEmailOrMobile) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemUserAuthVO getAuthByUsernameOrEmailOrMobile(
                    String usernameOrEmailOrMobile, String internalSecret) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemUserVO get(Long id) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemUserVO create(SystemUserSaveDTO systemUserSaveDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemUserVO update(SystemUserSaveDTO systemUserSaveDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public Boolean delete(Long id) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }
        };
    }
}

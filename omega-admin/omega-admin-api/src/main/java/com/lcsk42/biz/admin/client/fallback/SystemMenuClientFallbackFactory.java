package com.lcsk42.biz.admin.client.fallback;

import com.lcsk42.biz.admin.client.SystemMenuClient;
import com.lcsk42.biz.admin.model.dto.SystemMenuDTO;
import com.lcsk42.biz.admin.model.vo.SystemMenuVO;
import com.lcsk42.frameworks.starter.convention.errorcode.BaseErrorCode;
import com.lcsk42.frameworks.starter.convention.model.response.PageResult;
import org.springframework.cloud.openfeign.FallbackFactory;

import java.util.List;

public class SystemMenuClientFallbackFactory implements FallbackFactory<SystemMenuClient> {

    @Override
    public SystemMenuClient create(Throwable cause) {
        return new SystemMenuClient() {
            @Override
            public PageResult<SystemMenuVO> page(SystemMenuDTO systemMenuDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public List<SystemMenuVO> tree() {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemMenuVO get(Long id) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemMenuVO create(SystemMenuDTO systemMenuDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public SystemMenuVO update(SystemMenuDTO systemMenuDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public Boolean delete(Long id) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }
        };
    }
}

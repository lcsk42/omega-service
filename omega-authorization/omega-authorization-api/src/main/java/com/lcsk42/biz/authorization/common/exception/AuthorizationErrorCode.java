package com.lcsk42.biz.authorization.common.exception;

import com.lcsk42.frameworks.starter.convention.enums.BusinessDomainEnum;
import com.lcsk42.frameworks.starter.convention.enums.ErrorSourceEnum;
import com.lcsk42.frameworks.starter.convention.errorcode.ErrorCode;
import com.lcsk42.frameworks.starter.convention.model.ErrorNumber;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AuthorizationErrorCode implements ErrorCode {

    LOGIN_FAILED(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(400),
            "error.authorization.login-failed"),

    LOGIN_LOCKED(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(429),
            "error.authorization.login-locked"),

    LOGOUT_FAILED(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(500),
            "error.authorization.logout-failed"),

    ;

    /**
     * 错误来源（客户端/服务端/远程）。
     */
    private final ErrorSourceEnum errorSourceEnum;

    /**
     * 错误发生的业务域。
     */
    private final BusinessDomainEnum businessDomainEnum;

    /**
     * 业务域内的唯一错误编号。
     */
    private final ErrorNumber errorNumber;

    /**
     * 国际化消息 Key，对应 messages*.properties 中的文案键。
     */
    private final String messageKey;
}

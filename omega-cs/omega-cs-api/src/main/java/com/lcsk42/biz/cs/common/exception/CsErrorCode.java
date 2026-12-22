package com.lcsk42.biz.cs.common.exception;

import com.lcsk42.frameworks.starter.convention.enums.BusinessDomainEnum;
import com.lcsk42.frameworks.starter.convention.enums.ErrorSourceEnum;
import com.lcsk42.frameworks.starter.convention.errorcode.ErrorCode;
import com.lcsk42.frameworks.starter.convention.model.ErrorNumber;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CsErrorCode implements ErrorCode {

    CHAT_RECORD_SUBMIT_TOO_FREQUENT(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(429),
            "error.cs.chat-record-submit-too-frequent"),

    INVALID_CHAT_CONFIG(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(400),
            "error.cs.invalid-chat-config"),

    ;

    private final ErrorSourceEnum errorSourceEnum;

    private final BusinessDomainEnum businessDomainEnum;

    private final ErrorNumber errorNumber;

    private final String messageKey;
}

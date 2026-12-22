package com.lcsk42.biz.file.common.exception;

import com.lcsk42.frameworks.starter.convention.enums.BusinessDomainEnum;
import com.lcsk42.frameworks.starter.convention.enums.ErrorSourceEnum;
import com.lcsk42.frameworks.starter.convention.errorcode.ErrorCode;
import com.lcsk42.frameworks.starter.convention.model.ErrorNumber;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FileBizErrorCode implements ErrorCode {

    INVALID_SIGNATURE_DURATION(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.FILE,
            ErrorNumber.of(400),
            "error.file.invalid-signature-duration"),

    ;

    private final ErrorSourceEnum errorSourceEnum;

    private final BusinessDomainEnum businessDomainEnum;

    private final ErrorNumber errorNumber;

    private final String messageKey;
}

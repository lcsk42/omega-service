package com.lcsk42.biz.admin.common.exception;

import com.lcsk42.frameworks.starter.convention.enums.BusinessDomainEnum;
import com.lcsk42.frameworks.starter.convention.enums.ErrorSourceEnum;
import com.lcsk42.frameworks.starter.convention.errorcode.ErrorCode;
import com.lcsk42.frameworks.starter.convention.model.ErrorNumber;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AdminErrorCode implements ErrorCode {

    ID_REQUIRED(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(400),
            "error.admin.id-required"),

    ACCESS_DENIED(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(403),
            "error.admin.access-denied"),

    USER_NOT_FOUND(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(404),
            "error.admin.user-not-found"),

    USERNAME_EXISTS(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(409),
            "error.admin.username-exists"),

    PASSWORD_INVALID(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(400),
            "error.admin.password-invalid"),

    INTERNAL_USER_PROTECTED(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(403),
            "error.admin.internal-user-protected"),

    ORG_NOT_FOUND(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(404),
            "error.admin.org-not-found"),

    ORG_PARENT_INVALID(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(400),
            "error.admin.org-parent-invalid"),

    ROLE_NOT_FOUND(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(404),
            "error.admin.role-not-found"),

    ROLE_CODE_EXISTS(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(409),
            "error.admin.role-code-exists"),

    PERMISSION_NOT_FOUND(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(404),
            "error.admin.permission-not-found"),

    PERMISSION_CODE_EXISTS(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(409),
            "error.admin.permission-code-exists"),

    MENU_NOT_FOUND(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(404),
            "error.admin.menu-not-found"),

    EMAIL_EXISTS(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(409),
            "error.admin.email-exists"),

    MOBILE_EXISTS(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(409),
            "error.admin.mobile-exists"),

    PASSWORD_INCORRECT(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(400),
            "error.admin.password-incorrect"),

    REGISTER_TOO_FREQUENT(
            ErrorSourceEnum.CLIENT,
            BusinessDomainEnum.COMMON,
            ErrorNumber.of(429),
            "error.admin.register-too-frequent"),

    ;

    private final ErrorSourceEnum errorSourceEnum;

    private final BusinessDomainEnum businessDomainEnum;

    private final ErrorNumber errorNumber;

    private final String messageKey;
}

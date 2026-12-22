package com.lcsk42.biz.authorization.security;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.Collection;
import java.util.Objects;

/**
 * 自定义用户主体会被 Spring Authorization Server 序列化到 oauth2_authorization 表的
 * attributes 字段中（换取 Token 时再反序列化），因此需要显式提供 Jackson 反序列化入口。
 */
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class OmegaUserDetails implements UserDetails {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long userId;

    private final Long orgId;

    private final String username;

    private final String email;

    private final String mobile;

    private final boolean internal;

    private final boolean disabled;

    private final transient String password;

    private final Collection<? extends GrantedAuthority> authorities;

    @JsonCreator
    public OmegaUserDetails(
            @JsonProperty("userId") Long userId,
            @JsonProperty("orgId") Long orgId,
            @JsonProperty("username") String username,
            @JsonProperty("email") String email,
            @JsonProperty("mobile") String mobile,
            @JsonProperty("internal") boolean internal,
            @JsonProperty("disabled") boolean disabled,
            @JsonProperty("password") String password,
            @JsonProperty("authorities") Collection<? extends GrantedAuthority> authorities) {
        this.userId = userId;
        this.orgId = orgId;
        this.username = username;
        this.email = email;
        this.mobile = mobile;
        this.internal = internal;
        this.disabled = disabled;
        this.password = password;
        this.authorities = authorities;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    /**
     * 密码哈希仅用于登录认证，不应持久化到 OAuth2 授权记录中。
     */
    @Override
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isEnabled() {
        return !disabled;
    }

    /**
     * 以用户唯一标识判断相等：SessionRegistry 以 principal 作为键保存会话，
     * 授权记录反序列化出的 OmegaUserDetails 必须能与登录会话中的实例匹配，
     * 否则换取 Token 时无法关联 SessionInformation，ID Token 会缺失 sid 声明，
     * 导致登出时 sid 校验失败。
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OmegaUserDetails that)) {
            return false;
        }
        return Objects.equals(userId, that.userId)
                && Objects.equals(username, that.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, username);
    }
}

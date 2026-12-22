package com.lcsk42.biz.authorization.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "framework.oauth2")
public class OAuth2Properties {

    /**
     * 对外暴露的 Issuer 地址，必须与客户端访问授权服务器的根地址一致。
     */
    private String issuer = "http://localhost:8080";

    private Jwk jwk = new Jwk();

    private WebClient webClient = new WebClient();

    private ServiceClient serviceClient = new ServiceClient();

    @Getter
    @Setter
    public static class Jwk {

        private String keyId = "omega-oauth2";

        /**
         * PKCS#8 RSA 私钥（PEM 或单行 Base64）。为空时启动会生成临时密钥，仅适合本地开发。
         */
        private String privateKey = "";
    }

    @Getter
    @Setter
    public static class WebClient {

        private String clientId = "omega-web";

        private List<String> redirectUris = new ArrayList<>(
                List.of("http://127.0.0.1:8080/login/oauth2/code/omega-web"));

        private List<String> postLogoutRedirectUris = new ArrayList<>(
                List.of("http://127.0.0.1:8080/"));

        private List<String> scopes = new ArrayList<>(
                List.of("openid", "profile", "email", "read", "write"));

        private boolean requireAuthorizationConsent = false;

        private Duration accessTokenTtl = Duration.ofMinutes(15);

        private Duration refreshTokenTtl = Duration.ofDays(30);

        private Duration authorizationCodeTtl = Duration.ofMinutes(5);
    }

    @Getter
    @Setter
    public static class ServiceClient {

        private String clientId = "omega-service";

        /**
         * 机密客户端密钥，需通过环境变量提供，未配置时不创建该客户端。
         */
        private String clientSecret = "";

        private List<String> scopes = new ArrayList<>(
                List.of("service.read", "service.write"));

        private Duration accessTokenTtl = Duration.ofMinutes(30);
    }
}

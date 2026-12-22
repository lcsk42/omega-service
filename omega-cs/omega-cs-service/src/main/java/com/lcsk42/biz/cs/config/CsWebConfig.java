package com.lcsk42.biz.cs.config;

import com.lcsk42.frameworks.starter.cache.core.Cache;
import com.lcsk42.frameworks.starter.common.util.UserContext;
import com.lcsk42.frameworks.starter.convention.model.BaseUserInfoDTO;
import com.lcsk42.frameworks.starter.core.constant.RedisKeyConstant;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
@RequiredArgsConstructor
public class CsWebConfig implements WebMvcConfigurer {

    private final Cache cache;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AuthInterceptor(cache))
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/initialize/**",
                        "/error",
                        "/actuator/**",
                        "/doc.html",
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/webjars/**",
                        "/favicon.ico");
    }

    private static class AuthInterceptor implements HandlerInterceptor {

        private final Cache cache;

        private AuthInterceptor(Cache cache) {
            this.cache = cache;
        }

        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                Object handler) throws IOException {
            if (HttpMethod.OPTIONS.matches(request.getMethod()) || isPublicEndpoint(request)
                    || isAuthenticated()) {
                return true;
            }
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"code\":\"401\",\"message\":\"Unauthorized\"}");
            return false;
        }

        private boolean isPublicEndpoint(HttpServletRequest request) {
            String path = request.getRequestURI();
            String contextPath = request.getContextPath();
            if (StringUtils.isNotBlank(contextPath) && path.startsWith(contextPath)) {
                path = path.substring(contextPath.length());
            }
            if (path.length() > 1 && path.endsWith("/")) {
                path = path.substring(0, path.length() - 1);
            }
            if (HttpMethod.GET.matches(request.getMethod()) && "/chat/config".equals(path)) {
                return true;
            }
            return HttpMethod.POST.matches(request.getMethod()) && "/chat/record".equals(path);
        }

        private boolean isAuthenticated() {
            BaseUserInfoDTO user = UserContext.getUser();
            if (user == null || user.getUserId() == null || StringUtils.isBlank(user.getToken())) {
                return false;
            }
            String cachedToken = cache.get(
                    RedisKeyConstant.User.getUserAccessToken(user.getUserId()));
            if (StringUtils.isBlank(cachedToken)) {
                return false;
            }
            String presentedToken = user.getToken().replace("Bearer", "").trim();
            return cachedToken.equals(presentedToken);
        }
    }
}

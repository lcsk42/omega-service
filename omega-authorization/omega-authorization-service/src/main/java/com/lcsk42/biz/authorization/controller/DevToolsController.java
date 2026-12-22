package com.lcsk42.biz.authorization.controller;

import com.lcsk42.frameworks.starter.web.annotation.RawResponse;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 处理 Chrome DevTools 自动探测请求，避免该请求被 Spring Security 保存为登录后的跳转目标。
 */
@Hidden
@RestController
public class DevToolsController {

    @GetMapping(value = "/.well-known/appspecific/com.chrome.devtools.json",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @RawResponse
    public String handleChromeDevTools() {
        return "{}";
    }
}

package com.lcsk42.biz.authorization.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.HtmlUtils;

import java.util.Arrays;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class OAuth2ConsentController {

    private final RegisteredClientRepository registeredClientRepository;

    @GetMapping("/oauth2/consent")
    public ResponseEntity<String> consent(
            @RequestParam("client_id") String clientId,
            @RequestParam(value = "scope", required = false, defaultValue = "") String scope,
            @RequestParam(value = "state", required = false, defaultValue = "") String state) {
        RegisteredClient registeredClient = registeredClientRepository.findByClientId(clientId);
        if (registeredClient == null) {
            return ResponseEntity.badRequest()
                    .contentType(MediaType.TEXT_HTML)
                    .body("<html><body>无效的客户端</body></html>");
        }
        List<String> scopes = Arrays.stream(scope.split(" "))
                .filter(StringUtils::hasText)
                .toList();
        String escapedClientId = HtmlUtils.htmlEscape(clientId);
        String escapedState = HtmlUtils.htmlEscape(state);
        String clientName = HtmlUtils.htmlEscape(registeredClient.getClientName());
        StringBuilder html = new StringBuilder();
        html.append("<!doctype html><html lang=\"zh-CN\"><head><meta charset=\"UTF-8\">")
                .append("<title>授权确认</title>")
                .append("<style>body{font-family:system-ui,-apple-system,sans-serif;max-width:480px;")
                .append("margin:48px auto;padding:0 16px;color:#1f2937}")
                .append(".card{border:1px solid #e5e7eb;border-radius:12px;padding:24px}")
                .append(".scope{display:flex;gap:8px;margin:8px 0}")
                .append("button{padding:8px 16px;border-radius:8px;border:1px solid #d1d5db;")
                .append("background:#2563eb;color:#fff;cursor:pointer;margin-right:8px}")
                .append("button.deny{background:#fff;color:#111827}</style></head><body>")
                .append("<div class=\"card\"><h2>授权确认</h2><p>应用 <strong>")
                .append(clientName)
                .append("</strong> 请求访问你的账号，并申请以下权限：</p>")
                .append("<form method=\"post\" action=\"/oauth2/authorize\">")
                .append("<input type=\"hidden\" name=\"client_id\" value=\"")
                .append(escapedClientId)
                .append("\">")
                .append("<input type=\"hidden\" name=\"state\" value=\"")
                .append(escapedState)
                .append("\">");
        for (String requestedScope : scopes) {
            String escapedScope = HtmlUtils.htmlEscape(requestedScope);
            html.append("<label class=\"scope\"><input type=\"checkbox\" name=\"scope\" value=\"")
                    .append(escapedScope)
                    .append("\" checked> <span>")
                    .append(escapedScope)
                    .append("</span></label>");
        }
        html.append("<div style=\"margin-top:16px\"><button type=\"submit\">同意授权</button>")
                .append("</form><form method=\"post\" action=\"/oauth2/authorize\" ")
                .append("style=\"display:inline\"><input type=\"hidden\" name=\"client_id\" value=\"")
                .append(escapedClientId)
                .append("\"><input type=\"hidden\" name=\"state\" value=\"")
                .append(escapedState)
                .append("\"><button class=\"deny\" type=\"submit\">拒绝</button></form>")
                .append("</div></div></body></html>");
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(html.toString());
    }
}

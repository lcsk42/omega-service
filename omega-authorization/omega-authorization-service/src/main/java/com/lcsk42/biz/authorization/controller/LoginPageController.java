package com.lcsk42.biz.authorization.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.WebAttributes;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.util.HtmlUtils;

/**
 * 自定义登录页，替代 Spring Security 默认生成的登录页。
 */
@Slf4j
@Controller
public class LoginPageController {

    private static final String LOGIN_TEMPLATE = """
            <!doctype html>
            <html lang="zh-CN">
            <head>
              <meta charset="UTF-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0">
              <title>登录 · Omega</title>
              <style>
                :root {
                  color-scheme: light dark;
                  --bg: #f4f4f5;
                  --bg-glow-1: rgba(99, 102, 241, 0.18);
                  --bg-glow-2: rgba(168, 85, 247, 0.14);
                  --card: #ffffff;
                  --card-border: rgba(24, 24, 27, 0.08);
                  --text: #18181b;
                  --muted: #71717a;
                  --input-bg: #ffffff;
                  --input-border: #e4e4e7;
                  --input-focus: #6366f1;
                  --primary: #18181b;
                  --primary-hover: #27272a;
                  --primary-text: #fafafa;
                  --danger-bg: #fef2f2;
                  --danger-border: #fecaca;
                  --danger-text: #b91c1c;
                  --success-bg: #f0fdf4;
                  --success-border: #bbf7d0;
                  --success-text: #15803d;
                  --shadow: 0 24px 60px -24px rgba(24, 24, 27, 0.28);
                }
                @media (prefers-color-scheme: dark) {
                  :root {
                    --bg: #09090b;
                    --bg-glow-1: rgba(99, 102, 241, 0.24);
                    --bg-glow-2: rgba(168, 85, 247, 0.18);
                    --card: #111113;
                    --card-border: rgba(250, 250, 250, 0.1);
                    --text: #fafafa;
                    --muted: #a1a1aa;
                    --input-bg: rgba(250, 250, 250, 0.04);
                    --input-border: rgba(250, 250, 250, 0.14);
                    --input-focus: #818cf8;
                    --primary: #fafafa;
                    --primary-hover: #e4e4e7;
                    --primary-text: #18181b;
                    --danger-bg: rgba(239, 68, 68, 0.12);
                    --danger-border: rgba(239, 68, 68, 0.35);
                    --danger-text: #fca5a5;
                    --success-bg: rgba(34, 197, 94, 0.12);
                    --success-border: rgba(34, 197, 94, 0.35);
                    --success-text: #86efac;
                    --shadow: 0 24px 60px -24px rgba(0, 0, 0, 0.7);
                  }
                }
                * { box-sizing: border-box; }
                html, body { height: 100%; }
                body {
                  margin: 0;
                  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC",
                    "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
                  color: var(--text);
                  background:
                    radial-gradient(900px 480px at 15% 10%, var(--bg-glow-1), transparent 60%),
                    radial-gradient(800px 520px at 85% 90%, var(--bg-glow-2), transparent 60%),
                    var(--bg);
                  display: flex;
                  align-items: center;
                  justify-content: center;
                  padding: 24px;
                  -webkit-font-smoothing: antialiased;
                }
                .card {
                  width: 100%;
                  max-width: 400px;
                  background: var(--card);
                  border: 1px solid var(--card-border);
                  border-radius: 20px;
                  box-shadow: var(--shadow);
                  padding: 36px 32px 30px;
                }
                .brand {
                  display: flex;
                  flex-direction: column;
                  align-items: center;
                  gap: 12px;
                  margin-bottom: 26px;
                  text-align: center;
                }
                .logo {
                  width: 48px;
                  height: 48px;
                  border-radius: 14px;
                  background: var(--primary);
                  color: var(--primary-text);
                  display: flex;
                  align-items: center;
                  justify-content: center;
                  font-size: 26px;
                  font-weight: 700;
                  line-height: 1;
                }
                h1 {
                  margin: 0;
                  font-size: 22px;
                  font-weight: 650;
                  letter-spacing: -0.02em;
                }
                .subtitle {
                  margin: 0;
                  color: var(--muted);
                  font-size: 14px;
                }
                .alert {
                  border-radius: 12px;
                  padding: 10px 12px;
                  font-size: 13px;
                  line-height: 1.5;
                  margin-bottom: 16px;
                  border: 1px solid transparent;
                }
                .alert-error {
                  background: var(--danger-bg);
                  border-color: var(--danger-border);
                  color: var(--danger-text);
                }
                .alert-success {
                  background: var(--success-bg);
                  border-color: var(--success-border);
                  color: var(--success-text);
                }
                form { display: flex; flex-direction: column; gap: 16px; }
                .field { display: flex; flex-direction: column; gap: 6px; }
                label { font-size: 13px; font-weight: 550; }
                input[type="text"], input[type="password"] {
                  width: 100%;
                  height: 42px;
                  padding: 0 12px;
                  font-size: 14px;
                  color: var(--text);
                  background: var(--input-bg);
                  border: 1px solid var(--input-border);
                  border-radius: 10px;
                  outline: none;
                  transition: border-color 0.15s ease, box-shadow 0.15s ease;
                }
                input::placeholder { color: var(--muted); opacity: 0.8; }
                input:focus {
                  border-color: var(--input-focus);
                  box-shadow: 0 0 0 3px color-mix(in srgb, var(--input-focus) 22%, transparent);
                }
                button[type="submit"] {
                  height: 42px;
                  margin-top: 4px;
                  border: none;
                  border-radius: 10px;
                  background: var(--primary);
                  color: var(--primary-text);
                  font-size: 14px;
                  font-weight: 600;
                  cursor: pointer;
                  transition: background 0.15s ease, transform 0.05s ease;
                }
                button[type="submit"]:hover { background: var(--primary-hover); }
                button[type="submit"]:active { transform: translateY(1px); }
                .footer {
                  margin-top: 20px;
                  text-align: center;
                  font-size: 12px;
                  color: var(--muted);
                }
              </style>
            </head>
            <body>
              <main class="card">
                <div class="brand">
                  <div class="logo" aria-hidden="true">Ω</div>
                  <div>
                    <h1>Omega 统一认证</h1>
                    <p class="subtitle">登录以继续访问管理控制台</p>
                  </div>
                </div>
                {{messageBlock}}
                <form method="post" action="/auth/login" autocomplete="on">
                  <input type="hidden" name="{{csrfParameter}}" value="{{csrfToken}}">
                  <div class="field">
                    <label for="username">用户名 / 邮箱 / 手机号</label>
                    <input type="text" id="username" name="username" placeholder="请输入用户名"
                           autocomplete="username" autofocus required>
                  </div>
                  <div class="field">
                    <label for="password">密码</label>
                    <input type="password" id="password" name="password" placeholder="请输入密码"
                           autocomplete="current-password" required>
                  </div>
                  <button type="submit">登录</button>
                </form>
                <p class="footer">受 Omega 统一身份认证保护</p>
              </main>
            </body>
            </html>
            """;

    @GetMapping(value = "/auth/login", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> loginPage(HttpServletRequest request) {
        Object csrfAttribute = request.getAttribute(CsrfToken.class.getName());
        String csrfParameter = "_csrf";
        String csrfToken = "";
        if (csrfAttribute instanceof CsrfToken token) {
            csrfParameter = token.getParameterName();
            csrfToken = token.getToken();
        }

        String messageBlock = "";
        if (request.getParameter("error") != null) {
            String message = resolveErrorMessage(request);
            messageBlock = "<div class=\"alert alert-error\" role=\"alert\">"
                    + HtmlUtils.htmlEscape(message) + "</div>";
        } else if (request.getParameter("logout") != null) {
            messageBlock = "<div class=\"alert alert-success\" role=\"status\">您已退出登录</div>";
        }

        String html = LOGIN_TEMPLATE
                .replace("{{messageBlock}}", messageBlock)
                .replace("{{csrfParameter}}", HtmlUtils.htmlEscape(csrfParameter))
                .replace("{{csrfToken}}", HtmlUtils.htmlEscape(csrfToken));
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(new MediaType(MediaType.TEXT_HTML, StandardCharsets.UTF_8))
                .body(html);
    }

    private String resolveErrorMessage(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object exception = session.getAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);
            if (exception instanceof AuthenticationException authException
                    && StringUtils.isNotBlank(authException.getMessage())) {
                return authException.getMessage();
            }
        }
        return "用户名或密码错误，请重试";
    }
}

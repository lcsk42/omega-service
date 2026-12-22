package com.lcsk42.biz.cs.service.impl;

import com.lcsk42.frameworks.starter.message.websocket.service.WebSocketClientService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;

/**
 * WebSocket 客户端 ID 解析：优先取握手请求参数 clientId，其次取请求头 X-Client-Id。
 */
@Component
public class QueryParamWebSocketClientService implements WebSocketClientService {

    private static final String CLIENT_ID_PARAM = "clientId";

    private static final String CLIENT_ID_HEADER = "X-Client-Id";

    @Override
    public String getClientId(ServletServerHttpRequest request) {
        String clientId = request.getServletRequest().getParameter(CLIENT_ID_PARAM);
        if (StringUtils.isBlank(clientId)) {
            clientId = request.getServletRequest().getHeader(CLIENT_ID_HEADER);
        }
        return StringUtils.trimToNull(clientId);
    }
}

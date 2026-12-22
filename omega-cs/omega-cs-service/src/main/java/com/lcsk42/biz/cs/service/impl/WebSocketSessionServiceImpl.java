package com.lcsk42.biz.cs.service.impl;

import com.lcsk42.frameworks.starter.message.websocket.service.WebSocketSessionService;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.WebSocketSession;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WebSocketSessionServiceImpl implements WebSocketSessionService {

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void add(String key, WebSocketSession session) {
        if (key != null && session != null) {
            sessions.put(key, session);
        }
    }

    @Override
    public void delete(String key) {
        if (key != null) {
            sessions.remove(key);
        }
    }

    @Override
    public WebSocketSession get(String key) {
        return key == null ? null : sessions.get(key);
    }

    @Override
    public Collection<WebSocketSession> listAll() {
        return List.copyOf(sessions.values());
    }

    @Override
    public Set<String> listAllSessionIds() {
        return Set.copyOf(sessions.keySet());
    }
}

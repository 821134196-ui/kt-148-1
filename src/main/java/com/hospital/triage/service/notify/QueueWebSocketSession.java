package com.hospital.triage.service.notify;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
@ServerEndpoint("/ws/queue/{scope}/{scopeId}")
public class QueueWebSocketSession {

    private static final AtomicInteger onlineCount = new AtomicInteger(0);

    private Session session;
    private String scope;
    private String scopeId;

    private static WebSocketPushService pushService;

    public static void setPushService(WebSocketPushService service) {
        pushService = service;
    }

    @OnOpen
    public void onOpen(Session session, @PathParam("scope") String scope, @PathParam("scopeId") String scopeId) {
        this.session = session;
        this.scope = scope;
        this.scopeId = scopeId;
        onlineCount.incrementAndGet();

        if ("doctor".equals(scope)) {
            pushService.addSession(scopeId, this);
        } else if ("screen".equals(scope)) {
            pushService.addSession("ALL", this);
        }
        log.info("WebSocket连接: scope={}, scopeId={}, 当前在线数={}", scope, scopeId, onlineCount.get());
    }

    @OnClose
    public void onClose() {
        onlineCount.decrementAndGet();
        if ("doctor".equals(scope)) {
            pushService.removeSession(scopeId, this);
        } else if ("screen".equals(scope)) {
            pushService.removeSession("ALL", this);
        }
        log.info("WebSocket关闭: scope={}, scopeId={}, 当前在线数={}", scope, scopeId, onlineCount.get());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        log.debug("收到WebSocket消息: {}", message);
    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket错误", error);
    }

    public void sendMessage(String message) throws IOException {
        this.session.getBasicRemote().sendText(message);
    }
}

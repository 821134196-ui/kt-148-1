package com.hospital.triage.config;

import com.hospital.triage.service.notify.QueueWebSocketSession;
import com.hospital.triage.service.notify.WebSocketPushService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

@Configuration
public class WebSocketConfig {

    @Resource
    private WebSocketPushService pushService;

    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }

    @PostConstruct
    public void initWebSocket() {
        QueueWebSocketSession.setPushService(pushService);
    }
}

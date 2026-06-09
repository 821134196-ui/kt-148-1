package com.hospital.triage.service.notify;

import cn.hutool.json.JSONUtil;
import com.hospital.triage.entity.queue.WaitingQueue;
import com.hospital.triage.service.queue.WaitingQueueService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Slf4j
@Component
public class WebSocketPushService {

    @Resource
    private WaitingQueueService queueService;

    private final ConcurrentHashMap<String, CopyOnWriteArraySet<QueueWebSocketSession>> sessions = new ConcurrentHashMap<>();

    public void addSession(String doctorId, QueueWebSocketSession session) {
        sessions.computeIfAbsent(doctorId, k -> new CopyOnWriteArraySet<>()).add(session);
        log.info("WebSocket连接建立: doctorId={}", doctorId);
    }

    public void removeSession(String doctorId, QueueWebSocketSession session) {
        CopyOnWriteArraySet<QueueWebSocketSession> set = sessions.get(doctorId);
        if (set != null) {
            set.remove(session);
            if (set.isEmpty()) {
                sessions.remove(doctorId);
            }
        }
    }

    public void broadcastQueueUpdate(Long doctorId) {
        List<WaitingQueue> queueList = queueService.getActiveQueueByDoctor(doctorId);
        String message = JSONUtil.toJsonStr(queueList);

        CopyOnWriteArraySet<QueueWebSocketSession> set = sessions.get(String.valueOf(doctorId));
        if (set != null) {
            set.forEach(session -> {
                try {
                    session.sendMessage(message);
                } catch (Exception e) {
                    log.warn("WebSocket推送失败: {}", e.getMessage());
                }
            });
        }

        CopyOnWriteArraySet<QueueWebSocketSession> allSet = sessions.get("ALL");
        if (allSet != null) {
            allSet.forEach(session -> {
                try {
                    session.sendMessage(message);
                } catch (Exception e) {
                    log.warn("WebSocket大屏推送失败: {}", e.getMessage());
                }
            });
        }
    }
}

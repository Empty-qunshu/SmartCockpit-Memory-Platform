package com.example.session;

import com.example.dto.DeviceSessionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class DeviceSessionManager {

    private final Map<String, DeviceSession> sessions = new ConcurrentHashMap<>();

    private final Map<String, String> sessionIdToDeviceId = new ConcurrentHashMap<>();

    public void register(String deviceId, WebSocketSession session) {
        DeviceSession oldSession = sessions.put(deviceId, new DeviceSession(deviceId, session, LocalDateTime.now()));
        if (oldSession != null) {
            closeQuietly(oldSession.webSocketSession());
            sessionIdToDeviceId.remove(oldSession.webSocketSession().getId());
        }
        sessionIdToDeviceId.put(session.getId(), deviceId);
        log.info("Device session registered, deviceId={}", deviceId);
    }

    public void unregister(String deviceId) {
        DeviceSession session = sessions.remove(deviceId);
        if (session != null) {
            sessionIdToDeviceId.remove(session.webSocketSession().getId());
        }
        log.info("Device session unregistered, deviceId={}", deviceId);
    }

    public void unregisterBySessionId(String sessionId) {
        String deviceId = sessionIdToDeviceId.remove(sessionId);
        if (deviceId != null) {
            sessions.remove(deviceId);
            log.info("Device session unregistered, deviceId={}, sessionId={}", deviceId, sessionId);
        }
    }

    public boolean isOnline(String deviceId) {
        return sessions.containsKey(deviceId);
    }

    public boolean send(String deviceId, String payload) {
        DeviceSession session = sessions.get(deviceId);
        if (session == null) {
            return false;
        }
        WebSocketSession webSocketSession = session.webSocketSession();
        if (!webSocketSession.isOpen()) {
            unregister(deviceId);
            return false;
        }
        try {
            webSocketSession.sendMessage(new TextMessage(payload));
            return true;
        } catch (IOException e) {
            log.warn("Failed to send websocket message, deviceId={}", deviceId, e);
            unregister(deviceId);
            return false;
        }
    }

    public Set<String> onlineDeviceIds() {
        return Set.copyOf(sessions.keySet());
    }

    public List<DeviceSessionVO> onlineSessions() {
        return sessions.values().stream()
                .map(session -> {
                    DeviceSessionVO vo = new DeviceSessionVO();
                    vo.setDeviceId(session.deviceId());
                    vo.setConnectedAt(session.connectedAt());
                    return vo;
                })
                .toList();
    }

    private void closeQuietly(WebSocketSession session) {
        try {
            if (session.isOpen()) {
                session.close();
            }
        } catch (IOException e) {
            log.debug("Ignore websocket close failure, sessionId={}", session.getId(), e);
        }
    }

    private record DeviceSession(String deviceId, WebSocketSession webSocketSession, LocalDateTime connectedAt) {
    }
}

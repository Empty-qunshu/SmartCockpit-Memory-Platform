package com.example.websocket;

import com.example.session.DeviceSessionManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Component
@RequiredArgsConstructor
public class MemoryWebSocketServer extends TextWebSocketHandler {

    private final DeviceSessionManager deviceSessionManager;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String deviceId = resolveDeviceId(session);
        if (deviceId == null || deviceId.isBlank()) {
            closeInvalidSession(session);
            return;
        }
        deviceSessionManager.register(deviceId, session);
        log.info("WebSocket connected, deviceId={}, sessionId={}", deviceId, session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        if ("ping".equalsIgnoreCase(payload)) {
            session.sendMessage(new TextMessage("pong"));
            return;
        }
        log.debug("Received websocket message, sessionId={}, payload={}", session.getId(), payload);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        deviceSessionManager.unregisterBySessionId(session.getId());
        log.info("WebSocket closed, sessionId={}, status={}", session.getId(), status);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        deviceSessionManager.unregisterBySessionId(session.getId());
        log.warn("WebSocket transport error, sessionId={}", session.getId(), exception);
    }

    private String resolveDeviceId(WebSocketSession session) {
        if (session.getUri() == null) {
            return null;
        }
        return UriComponentsBuilder.fromUri(session.getUri())
                .build()
                .getQueryParams()
                .getFirst("deviceId");
    }

    private void closeInvalidSession(WebSocketSession session) {
        try {
            session.close(CloseStatus.BAD_DATA.withReason("deviceId is required"));
        } catch (Exception e) {
            log.debug("Ignore invalid websocket close failure, sessionId={}", session.getId(), e);
        }
    }
}

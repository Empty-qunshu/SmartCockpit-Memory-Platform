package com.example.config;

import com.example.websocket.MemoryWebSocketServer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final MemoryWebSocketServer memoryWebSocketServer;

    @Value("${memory.websocket.path:/ws/memory}")
    private String websocketPath;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(memoryWebSocketServer, websocketPath)
                .setAllowedOriginPatterns("*");
    }
}

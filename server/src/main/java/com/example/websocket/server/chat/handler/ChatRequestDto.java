package com.example.websocket.server.chat.handler;

/**
 * チャットへの発言内容。<br>
 * <br>
 */
public record ChatRequestDto(String roomId, String message) {
}
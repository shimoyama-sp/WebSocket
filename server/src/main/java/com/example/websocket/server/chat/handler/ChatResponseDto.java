package com.example.websocket.server.chat.handler;

/**
 * チャットルームに返す発言内容<br>
 */
public record ChatResponseDto(String username, String message, long messageDateTime, String messageType, int memberCount) {}

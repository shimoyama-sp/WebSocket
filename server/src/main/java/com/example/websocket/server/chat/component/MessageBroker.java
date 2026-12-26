package com.example.websocket.server.chat.component;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import com.example.websocket.server.chat.common.ChatRoomManager;
import com.example.websocket.server.chat.handler.ChatResponseDto;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class MessageBroker {

	private static final Logger logger = LoggerFactory.getLogger(MessageBroker.class);
	
	/** JSON 変換用 */
	private final ObjectMapper objectMapper = new ObjectMapper();

	public void addSession(String roomId, WebSocketSession session) {
		int memberCount = ChatRoomManager.joinRoom(roomId, session);
	}

	public void removeSession(String roomId, WebSocketSession session) {
		ChatRoomManager.leaveRoom(roomId, session);
	}
	
	public void broadcast(String roomId, ChatResponseDto dto) throws IOException {

		String message = objectMapper.writeValueAsString(dto);

		for (WebSocketSession session : ChatRoomManager.getMembers(roomId)) {

			if (session.isOpen()) {
				session.sendMessage(new TextMessage(message));
			}
		}
	}
}
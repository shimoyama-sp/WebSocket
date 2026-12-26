package com.example.websocket.server.chat.handler;

import java.util.Arrays;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.example.websocket.server.chat.common.ChatRoomManager;
import com.example.websocket.server.chat.component.MessageBroker;
import com.example.websocket.server.chat.server.entity.UserEntity;
import com.example.websocket.server.chat.service.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component("ChatWebSocketHandler")
public class ChatWebSocketHandler extends TextWebSocketHandler {

	private static final Logger logger = LoggerFactory.getLogger(ChatWebSocketHandler.class);

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Autowired
	private MessageBroker broker;

	@Autowired
	private ChatService chatService;

	@Override
	public void afterConnectionEstablished(WebSocketSession session) throws Exception {
		// インターセプターで保存した値を取得
		String sessionId = (String) session.getAttributes().get("session_token");
		String roomId = getRoomId(session);

		logger.debug("after connection.(roomId = {})", roomId);

		session.getAttributes().put("roomId", roomId);

		// 同じ部屋にいる同一のユーザのセッションを削除する
		ChatRoomManager.leaveRoom(roomId, sessionId);
		broker.addSession(roomId, session);

		broker.broadcast(roomId, enterMessage(roomId, sessionId));
	}

	/*
	 * セッションを閉じる (ユーザのチャットルーム退出、チャットルーム削除等の処理)
	 */
	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
		String roomId = (String) session.getAttributes().get("roomId");
		logger.info("remove room : {}", roomId);
		if (Objects.isNull(roomId)) {
			return;
		}

		if (status.equalsCode(ChatRoomManager.LEAVE_ROOM)) {
			broker.broadcast(roomId, leaveMessage(session));
			return;
		}

		if (status.equalsCode(ChatRoomManager.DELETE_ROOM)) {
			broker.broadcast(roomId, removeMessage(session));
			return;
		}

		// TODO 強制的に切断されたりした場合
		broker.removeSession(roomId, session);

		String sessionId = (String) session.getAttributes().get("session_token");
		UserEntity user = chatService.getUsername(sessionId);
		String message = (Objects.isNull(user)) ? "名無し" : user.getUsername() + "さんが退室しました。";

		int memberCount = chatService.countMember(roomId);
		
		ChatResponseDto dto = new ChatResponseDto("システム", message, System.currentTimeMillis(), "SYSTEM", memberCount);
		broker.broadcast(roomId, dto);
	}

	/**
	 * チャットルーム入出用メッセージを作成する。<br>
	 * <br>
	 * @param sessionId 入出したユーザのセッション情報
	 * @return メッセージ内容
	 */
	private ChatResponseDto enterMessage(String roomId, String sessionId) {
		UserEntity user = chatService.getUsername(sessionId);

		String message = user.getUsername() + "さんが入室しました。";
		
		int memberCount = chatService.countMember(roomId);

		return new ChatResponseDto("システム", message, System.currentTimeMillis(), "SYSTEM", memberCount);
	}

	/**
	 * チャットルーム退出用メッセージを作成する。<br>
	 * <br>
	 * @param session 退出したユーザのセッション情報
	 * @return メッセージ内容
	 */
	private ChatResponseDto leaveMessage(WebSocketSession session) {
		String sessionId = (String) session.getAttributes().get("session_token");
		UserEntity user = chatService.getUsername(sessionId);
		String message = (Objects.isNull(user)) ? "名無し" : user.getUsername() + "さんが退室しました。";
		
		String roomId = (String) session.getAttributes().get("roomId");
		int memberCount = chatService.countMember(roomId);

		return new ChatResponseDto("システム", message, System.currentTimeMillis(), "SYSTEM", memberCount);
	}

	/**
	 * チャットルーム削除用メッセージを作成する。<br>
	 * <br>
	 * @param session 退出したユーザのセッション情報
	 * @return メッセージ内容
	 */
	private ChatResponseDto removeMessage(WebSocketSession session) {
		String sessionId = (String) session.getAttributes().get("session_token");
		UserEntity user = chatService.getUsername(sessionId);

		logger.info("remove chat room(sessionId={})", sessionId);

		String message = "チャットルームが削除されました。";

		return new ChatResponseDto("システム", message, System.currentTimeMillis(), "SYSTEM", 0);
	}

	/*
	 * 発言の処理を行う。<br> 
	 */
	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {

		String sessionId = (String) session.getAttributes().get("session_token");
		String roomId = getRoomId(session);
		logger.debug("sessionId = {}, roomId = {}", sessionId, roomId);

		ChatRequestDto request = objectMapper.readValue(message.getPayload(), ChatRequestDto.class);

		logger.debug("roomId = {}, message={}", request.roomId(), request.message());

		int memberCount = chatService.countMember(roomId);
		UserEntity user = chatService.getUsername(sessionId);
		ChatResponseDto dto = new ChatResponseDto(user.getUsername(), request.message(), System.currentTimeMillis(),
				"CHAT", memberCount);
		broker.broadcast(roomId, dto);
	}

	/**
	 * リクエストパラメータにあるチャットルーム ID を取り出す。<br>
	 * <br>
	 * @param session
	 * @return
	 */
	private String getRoomId(WebSocketSession session) {

		String query = session.getUri().getQuery();

		return Arrays.stream(query.split("&"))
				.map(v -> v.split("="))
				.filter(v -> "roomId".equals(v[0]))
				.map(v -> v[1])
				.findFirst()
				.orElseThrow();
	}
}
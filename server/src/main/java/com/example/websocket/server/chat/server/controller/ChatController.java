package com.example.websocket.server.chat.server.controller;

import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.websocket.server.chat.server.entity.OperationResultEntity;
import com.example.websocket.server.chat.server.entity.RoomEntity;
import com.example.websocket.server.chat.server.entity.UserEntity;
import com.example.websocket.server.chat.service.ChatService;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = { "http://localhost", "https://localhost" }, allowCredentials = "true")
public class ChatController {

	private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

	@Autowired
	private ChatService chatService;

	/**
	 * ユーザ情報をと取得する。<br>
	 * <br>
	 * @param sessionId
	 * @return
	 */
	@GetMapping("/user")
	public ResponseEntity<OperationResultEntity> getUsername(
			@CookieValue(name = "session_token", required = true) String sessionId) {

		UserEntity entity = chatService.getUsername(sessionId);

		if (Objects.isNull(entity)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		} else {
			OperationResultEntity result = new OperationResultEntity();
			result.setResult("SUCCESS");
			result.setUsername(entity.getUsername());
			return ResponseEntity.ok().body(result);
		}
	}

	/**
	 * ロビー (待合室) の情報を取得する。<br>
	 * <br>
	 * @param sessionId
	 * @return
	 */
	@GetMapping("/lobby")
	public ResponseEntity<List<RoomEntity>> lobby(
			@CookieValue(name = "session_token", required = true) String sessionId) {

		UserEntity user = chatService.setUsername(sessionId);

		if (Objects.isNull(user)) {
			// 認証失敗
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		return ResponseEntity.ok().body(chatService.getRoomList());
	}

	/**
	 * チャットルームを追加する。<br>
	 * <br>
	 * @param sessionId セッション ID
	 * @param roomName チャットルーム名
	 * @return
	 */
	@GetMapping("/add")
	public ResponseEntity<OperationResultEntity> add(
			@CookieValue(name = "session_token", required = true) String sessionId,
			@RequestParam("roomName") String roomName) {
		logger.debug("add room [name={}]", roomName);

		String roomId = chatService.addRoom(roomName);

		OperationResultEntity result = new OperationResultEntity();

		if (Objects.isNull(roomId)) {
			result.setResult("ERROR");
			result.setMessage("チャットルームの登録失敗");
		} else {
			result.setResult("SUCCESS");
			result.setRoomId(roomId);
		}

		return ResponseEntity.ok()
				.body(result);
	}

	/**
	 * チャットルームに入出する。<br>
	 * <br<
	 * @param sessionId
	 * @param roomId
	 * @return
	 */
	@GetMapping("/room")
	public ResponseEntity<RoomEntity> enter(@CookieValue(name = "session_token", required = true) String sessionId,
			@RequestParam("roomId") String roomId) {

		logger.debug("enter room (id = {})", roomId);

		return ResponseEntity.ok()
				.body(chatService.enterRoom(roomId, sessionId));
	}

	/**
	 * チャットルームを退出する。<br>
	 * <br>
	 * @param sessionId
	 * @param roomId
	 * @return
	 */
	@GetMapping("/leave")
	public ResponseEntity<Void> leave(@CookieValue(name = "session_token", required = true) String sessionId,
			@RequestParam("roomId") String roomId) {

		logger.debug("leave room id = {}", roomId);

		chatService.leaveRoom(roomId, sessionId);

		return ResponseEntity.ok()
				.body(null);
	}

	/**
	 * チャットルームを削除する。<br>
	 * <br<
	 * @param sessionId
	 * @param roomId
	 * @return
	 */
	@DeleteMapping("/room")
	public ResponseEntity<OperationResultEntity> remove(
			@CookieValue(name = "session_token", required = true) String sessionId,
			@RequestParam("roomId") String roomId) {

		logger.debug("remove room (id = {})", roomId);

		OperationResultEntity result = new OperationResultEntity();

		if (chatService.removeRoom(roomId)) {
			result.setResult("SUCCESS");
			result.setRoomId(roomId);
			result.setMessage("チャットルームの削除成功");

			return ResponseEntity.ok().body(result);
		} else {
			result.setResult("ERROR");
			result.setRoomId(roomId);
			result.setMessage("チャットルームの削除失敗");
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
		}
	}

	/**
	 * ログアウトを行う。<br>
	 * <br>
	 * @param sessionId
	 * @return
	 */
	@GetMapping("/logout")
	public ResponseEntity<OperationResultEntity> logout(
			@CookieValue(name = "session_token", required = true) String sessionId) {
		// ユーザのセッション情報等を削除する
		chatService.logout(sessionId);

		OperationResultEntity result = new OperationResultEntity();
		result.setResult("SUCCESS");

		return ResponseEntity.ok().body(result);
	}
}
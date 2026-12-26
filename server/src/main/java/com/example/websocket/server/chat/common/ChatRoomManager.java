package com.example.websocket.server.chat.common;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;

/**
 * チャットルームを管理するクラス<br>
 * <br>
 */
public class ChatRoomManager {

	private static final Logger logger = LoggerFactory.getLogger(ChatRoomManager.class);

	private static final ChatRoomManager manager = new ChatRoomManager();

	/** チャットルームから退出したときの終了ステータス */
	public static final CloseStatus LEAVE_ROOM = new CloseStatus(4001, "leave room");

	/** チャットルームを削除したときの終了ステータス */
	public static final CloseStatus DELETE_ROOM = new CloseStatus(4010, "delete room");

	/** キー：チャットルーム ID、値：接続 */
	private final Map<String, Set<WebSocketSession>> sessionMap = new ConcurrentHashMap<>();

	/** キー：チャットルームID、値：チャットルーム情報 */
	private final Map<String, Room> roomMap = new ConcurrentHashMap<>();

	/**
	 * 外部からのインスタンスの作成を禁止する。<br>
	 * <br>
	 */
	private ChatRoomManager() {
	}

	public static List<String> getRoomIds() {
		return manager.getRoomIdList();
	}

	/**
	 * チャットルームを作成 (追加) する。<br>
	 * <br>
	 * @param name チャットルーム名
	 * @return
	 */
	public static String addRoom(String name) {
		return manager.createRoom(name);
	}

	/**
	 * チャットルームを削除する。<br>
	 * <br>
	 * @param roomId 削除対象となるチャットルーム ID
	 * @return 削除できた場合、true を返す。(削除済みや roomId が不正な場合は false)
	 */
	public static boolean removeRoom(String roomId) {
		return manager.destroyRoom(roomId);
	}

	/**
	 * チャットルームを取り出す。<br>
	 * <br>
	 * @param roomId チャットルーム ID
	 * @return 該当するチャットルームがない場合は null を返す
	 */
	public static Room getRoom(String roomId) {
		return manager.findRoom(roomId);
	}

	public static int getMemberCount(String roomId) {
		return Objects.isNull(roomId) ? 0 : manager.getCount(roomId);
	}

	/**
	 * チャットルームに参加する。<br>
	 * <br>
	 * @param roomId
	 * @param session
	 * @return 入室後の参加者数
	 */
	public static int joinRoom(String roomId, WebSocketSession session) {
		return manager.join(roomId, session);
	}

	/**
	 * チャットルームから退出する。<br>
	 * <br>
	 * 退出ボタンを押さないで削除されたときとか
	 * @param roomId
	 * @param session
	 */
	public static void leaveRoom(String roomId, WebSocketSession session) {
		manager.leave(roomId, session);
	}

	/**
	 * チャットルームから退出する。<br>
	 * <br>
	 * @param roomId 退出対象のチャットルーム ID
	 * @param sessionId 退出するユーザのセッション ID
	 */
	public static void leaveRoom(String roomId, String sessionId) {
		manager.leave(roomId, sessionId);
	}

	public static Set<WebSocketSession> getMembers(String roomId) {
		return manager.findMembers(roomId);
	}

	public static void logutSession(String sessionId) {
		manager.logout(sessionId);
	}

	/**
	 * チャットルーム ID の一覧を取得する。<br>
	 * <br>
	 * @return
	 */
	private List<String> getRoomIdList() {
		return List.of(roomMap.keySet().toArray(new String[0]));
	}

	/**
	 * チャットルームを作成する。<br>
	 * <br>
	 * @return
	 */
	private String createRoom(String name) {
		String roomId = UUID.randomUUID().toString();

		// 重複することはまずないけど、一応やっておく
		while (roomMap.containsKey(roomId)) {
			System.out.println(roomId);
			roomId = UUID.randomUUID().toString();
		}

		// TODO チャットルーム名の重複はチェック

		// チャットルームの追加
		roomMap.put(roomId, new Room(roomId, name, LocalDateTime.now()));

		logger.info("create room : {}", roomId);

		return roomId;
	}

	/**
	 * チャットルームを破棄する。<br>
	 * <br>
	 * チャットに参加している人が居ても破棄します。<br>
	 * <br>
	 * @param roomId
	 * @return 削除できた場合、true を返す。(削除済みや roomId が不正な場合は false)
	 */
	private boolean destroyRoom(String roomId) {
		boolean result = !Objects.isNull(roomMap.remove(roomId));
		logger.info("remove room : {} (result={})", roomId, result);

		// 参加者に削除メッセージを返す

		return result;
	}

	/**
	 * 
	 * @param roomId
	 * @return
	 */
	private Room findRoom(String roomId) {
		return roomMap.get(roomId);
	}

	/**
	 * チャットルームの参加人数を返す。<br>
	 * <br>
	 * @param roomId
	 * @return
	 */
	private int getCount(String roomId) {
		return sessionMap.getOrDefault(roomId, Collections.emptySet()).size();
	}

	/**
	 * チャットルームに参加する。<br>
	 * <br>
	 * @param roomId
	 * @param wsSession
	 * @return 参加後の参加者数
	 */
	private int join(String roomId, WebSocketSession wsSession) {

		logger.info("入出 : roomId={}", roomId);

		Set<WebSocketSession> sessions = sessionMap.computeIfAbsent(
				roomId, k -> ConcurrentHashMap.newKeySet());

		sessions.add(wsSession);
		sessionMap.put(roomId, sessions);

		return sessions.size();
	}

	private void leave(String roomId, WebSocketSession wsSession) {
		if (sessionMap.containsKey(roomId)) {
			sessionMap.get(roomId).remove(wsSession);
		}
	}

	/**
	 * 退出処理を行う。<br>
	 * <br>
	 * @param roomId
	 * @param sessionId
	 */
	private void leave(String roomId, String sessionId) {

		Set<WebSocketSession> sessions = sessionMap.get(roomId);

		// チャットルームのセッションがない場合は処理終了 (false を返す)
		if (CollectionUtils.isEmpty(sessions)) {
			return;
		}

		WebSocketSession session = sessions.stream()
				.filter(s -> Objects.equals(s.getAttributes().get("session_token"), sessionId)).findFirst()
				.orElse(null);

		if (Objects.isNull(session)) {
			return;
		}

		sessionMap.get(roomId).remove(session);

		try {
			session.close(LEAVE_ROOM);
		} catch (IOException e) {
			logger.warn("Session Closed Error.(sessionId={})", sessionId, e);
		}
	}

	private Set<WebSocketSession> findMembers(String roomId) {
		return sessionMap.getOrDefault(roomId, ConcurrentHashMap.newKeySet());
	}

	/**
	 * ユーザのログアウト処理を行う。<br>
	 * <br>
	 * セッション情報を削除する。<br>
	 * <br>
	 * @param sessionId 該当ユーザの ID
	 */
	private void logout(String sessionId) {

		sessionMap.values().forEach(sessions -> {
			sessions.removeIf(session -> {
				String token = (String) session.getAttributes().get("session_token");
				return Objects.equals(sessionId, token);
			});
		});
	}

	/**
	 * チャットルーム情報
	 */
	public record Room(String roomId, String name, LocalDateTime lastUpdatetime) {
	}
}

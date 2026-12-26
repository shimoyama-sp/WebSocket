package com.example.websocket.server.chat.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.websocket.server.chat.common.ChatRoomManager;
import com.example.websocket.server.chat.common.ChatRoomManager.Room;
import com.example.websocket.server.chat.component.AuthRequestComponent;
import com.example.websocket.server.chat.server.entity.RoomEntity;
import com.example.websocket.server.chat.server.entity.UserEntity;

@Service
public class ChatService {

	private static final Logger logger = LoggerFactory.getLogger(ChatService.class);

	/** ユーザ情報管理用マップ */
	private ConcurrentHashMap<String, UserEntity> sessionMap = new ConcurrentHashMap<>();

	@Autowired
	private AuthRequestComponent authRequestComponent;

	/**
	 * 認証サーバからトークンに紐づくユーザ情報を取り出す。<br>
	 * <br>
	 * @param sessionId
	 * @return エラーが発生した場合、null を返す
	 */
	public UserEntity setUsername(String sessionId) {

		UserEntity user = null;

		try {
			String username = authRequestComponent.fetchUserName(sessionId);

			user = new UserEntity();
			user.setSessionId(sessionId);
			user.setUsername(username);
			user.setLastAccessDatetime(new Date());

			sessionMap.put(sessionId, user);

		} catch (Exception e) {
			logger.warn("ユーザ認証エラー:sessionId={}", sessionId, e);
		}

		return user;
	}

	/**
	 * ユーザ情報を取り出す。<br>
	 * <br>
	 * @param sessionId
	 * @return データがない場合は空のデータ
	 */
	public UserEntity getUsername(String sessionId) {
		if (sessionMap.containsKey(sessionId)) {
			UserEntity user = sessionMap.get(sessionId);
			user.setLastAccessDatetime(new Date());

			return user;
		} else {
			// セッションがない場合は null を返す。
			// TODO 要検討
			// 本来なら、データが取れなかったので、何もしないってのが正しい
			logger.warn("session がない = {}", sessionId);
			return null;
		}
	}

	/**
	 * 現在のチャットルーム一覧を取得する。<br>
	 * <br>
	 * @return
	 */
	public List<RoomEntity> getRoomList() {

		List<String> roomIds = ChatRoomManager.getRoomIds();

		List<RoomEntity> result = new ArrayList<>();

		roomIds.forEach(id -> {
			ChatRoomManager.Room room = ChatRoomManager.getRoom(id);

			if (!Objects.isNull(room)) {
				RoomEntity entity = new RoomEntity();
				entity.setRoomId(id);
				entity.setName(room.name());
				entity.setCount(ChatRoomManager.getMemberCount(id));

				result.add(entity);
			}
		});

		return result;
	}

	/**
	 * チャットルームを追加する。<br>
	 * <br>
	 * @param roomName
	 * @return
	 */
	public String addRoom(String roomName) {
		logger.debug("create chat room : {}", roomName);
		return ChatRoomManager.addRoom(roomName);
	}

	/**
	 * チャットルームを破棄する。<br>
	 * <br>
	 * @param roomId
	 * @return
	 */
	public boolean removeRoom(String roomId) {
		logger.debug("remove chat room : {}", roomId);
		return ChatRoomManager.removeRoom(roomId);
	}

	/**
	 * チャットルームに入室する。<br>
	 * <br>
	 * @param roomId
	 * @param sessionId
	 * @return 入室できた場合 <code>true</code> を返す
	 */
	public RoomEntity enterRoom(String roomId, String sessionId) {
		logger.debug("enter roomId = {}", roomId);
		Room room = ChatRoomManager.getRoom(roomId);

		logger.debug("count = {}", ChatRoomManager.getMemberCount(roomId));

		RoomEntity result = new RoomEntity();
		result.setRoomId(roomId);
		result.setName(room.name());
		result.setCount(ChatRoomManager.getMemberCount(roomId));

		return result;
	}

	/**
	 * チャットルームから退出する。<br>
	 * <br>
	 * 退出処理（API）が呼び出されたときの処理を定義します。<br>
	 * 強制切断等については、API は検知できませんので、そういうケースでは呼び出されないことを前提としています。<br>
	 * <br>
	 * @param roomId
	 * @param sessionId
	 */
	public void leaveRoom(String roomId, String sessionId) {
		logger.debug("leave roomId = {}", roomId);

		ChatRoomManager.leaveRoom(roomId, sessionId);
	}

	/**
	 * ログアウト処理を行う。<br>
	 * <br>
	 * @param sessionId ログアウト対象ユーザ
	 */
	public void logout(String sessionId) {

		logger.info("logout : remove use session.");

		ChatRoomManager.logutSession(sessionId);

		if (Objects.isNull(sessionMap.remove(sessionId))) {
			logger.warn("logout user not found.");
		}
	}

	/**
	 * チャットルームの参加人数を取得する。<br>
	 * <br>
	 * @param roomId
	 * @return
	 */
	public int countMember(String roomId) {
		return ChatRoomManager.getMemberCount(roomId);
	}
}

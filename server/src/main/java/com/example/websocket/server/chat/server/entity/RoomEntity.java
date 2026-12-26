package com.example.websocket.server.chat.server.entity;

import java.io.Serializable;

import lombok.Data;

/**
 * チャットルーム情報<br>
 * <br>
 */
@Data
public class RoomEntity implements Serializable {

	/** チャットルーム ID */
	private String roomId;
	
	/** チャットルーム名 */
	private String name;
	
	/** 入室者数 */
	private int count;
}

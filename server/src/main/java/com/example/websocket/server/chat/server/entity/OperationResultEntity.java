package com.example.websocket.server.chat.server.entity;

import java.io.Serializable;

import lombok.Data;

/**
 * 操作結果用エンティティクラス<br>
 * <br>
 */
@Data
public class OperationResultEntity implements Serializable {

	/** 処理結果 */
	private String result;
	
	/** 処理したチャットルーム ID */
	private String roomId;
	
	/** ユーザ ID */
	private String userId;
	
	/** ユーザ名 */
	private String username;
	
	/** メッセージ */
	private String message;
}

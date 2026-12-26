package com.example.websocket.server.chat.server.entity;

import java.io.Serializable;
import java.util.Date;

import lombok.Data;

@Data
public class UserEntity implements Serializable{
	
	/** セッション ID */
	private String sessionId;

	/** ユーザ名 */
	private String username;
	
	/** 最終更新日時 */
	private Date lastAccessDatetime;
}

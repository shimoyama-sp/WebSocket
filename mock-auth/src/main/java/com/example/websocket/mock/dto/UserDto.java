package com.example.websocket.mock.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class UserDto {

	/** ID */
	private String id;
	
	/** パスワード */
	private String password;
	
	/** ユーザ名 */
	private String name;
	
	/** 認証後のトークン */
	private String token;
	
	/** 認証日時 */
	private LocalDateTime lastUpdatetime;
}

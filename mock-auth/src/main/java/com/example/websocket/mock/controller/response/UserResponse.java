package com.example.websocket.mock.controller.response;

import java.io.Serializable;

import lombok.Data;

@Data
public class UserResponse implements Serializable {

	/** トークン発行者 */
	private String iss;
	
	/** ユーザ識別子 */
	private String sub;
	
	/** メールアドレス */
	private String email;
	
	/** ユーザ名 */
	private String name;
	
	/** 認証日時 (UnixTime) */
	private long iat;
	
	/** Token の有効期限 (UnixTime) */
	private long exp;
}

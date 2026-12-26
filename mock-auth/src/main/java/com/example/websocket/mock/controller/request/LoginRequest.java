package com.example.websocket.mock.controller.request;

import java.io.Serializable;

import lombok.Data;

/**
 * ログイン用のリクエストパラメータを格納するためのエンティティクラス
 */
@Data
public class LoginRequest implements Serializable{

	private String id;
	
	private String password;
}

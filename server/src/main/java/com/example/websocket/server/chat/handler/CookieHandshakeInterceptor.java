package com.example.websocket.server.chat.handler;

import java.util.Map;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.WebUtils;

/**
 * クッキーを処理するためのハンドラークラス<br>
 * <br>
 */
public class CookieHandshakeInterceptor implements HandshakeInterceptor {

	private static final Logger logger = LoggerFactory.getLogger(CookieHandshakeInterceptor.class);

	/**
	 * クッキー情報をセッションに登録する。<br>
	 * <br>
	 */
	@Override
	public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
			WebSocketHandler wsHandler, Map<String, Object> attributes) {
		
		if (request instanceof ServletServerHttpRequest servletRequest) {
			HttpServletRequest req = servletRequest.getServletRequest();
			
			// "session_token" という名前のCookieを取得
			Cookie cookie = WebUtils.getCookie(req, "session_token");
			if (cookie != null) {
				// WebSocketSessionで使えるように保存
				attributes.put("session_token", cookie.getValue());
			}
		}

		// falseを返すと接続を拒否できる
		return true;
	}

	@Override
	public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
			WebSocketHandler wsHandler, Exception exception) {
	}
}
package com.example.websocket.server.chat.server.intercepter;

import java.util.Objects;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.WebUtils;

import com.example.websocket.server.chat.server.entity.UserEntity;
import com.example.websocket.server.chat.service.ChatService;

/**
 * Chat 用の API のアクセスログを取るための Interceptor<br>
 * <br>
 */
@Component
public class ChatAccessLogInterceptor implements HandlerInterceptor {

	private static final Logger logger = LoggerFactory.getLogger(ChatAccessLogInterceptor.class);

	@Autowired
	private ChatService chatService;

	/**
	 * アクセスログを取得する。<br>
	 * <br>
	 */
	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {

		String url = request.getRequestURI();

		logger.debug("url = {}", url);

		// ログインの場合とそれ以外で分ける
		if (Objects.equals("/api/chat/login", url)) {
			return true;
		}

		if (request instanceof ContentCachingRequestWrapper wrapped) {

			// ユーザトークンを取得
			Cookie cookie = WebUtils.getCookie(wrapped, "session_token");
			String token = Objects.isNull(cookie) ? null : cookie.getValue();
			String roomId = wrapped.getParameter("roomId");

			// リクエストボディの内容
			String body = wrapped.getContentAsString();

			// 本当ならユーザの ID をログに取りたい
			String username = null;
			if (!Objects.isNull(token)) {
				UserEntity user = chatService.getUsername(token);
				if (!Objects.isNull(user)) {
					username = user.getUsername();
				}
			}

			logger.info("access_log[{}, {}, {}, {}, {}]", System.currentTimeMillis(), url, username, roomId, body);
		}

		return true;
	}

	@Override
	public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
			throws Exception {
		HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
	}

}

package com.example.websocket.server.chat.server.filter;

import java.io.IOException;
import java.util.regex.Pattern;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;

/**
 * Web 側へのアクセス時のログを取得する。<br>
 * <br>
 */
@Component
public class WebServerRequestWrappingFilter extends OncePerRequestFilter {

	private static final Logger logger = LoggerFactory.getLogger(WebServerRequestWrappingFilter.class);

	/**
	 * アクセスログ除外パターン。<br>
	 * html, jpg, jpeg, gif, png, css, js, ico を除外する。
	 */
	public static final Pattern ACCESS_LOG_EXCLUDE_PATTERN =
	        Pattern.compile("(?i)\\.(?:html|jpg|jpeg|gif|png|css|js|ico)$");

	/**
	 * 
	 */
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		ContentCachingRequestWrapper wrapped = new ContentCachingRequestWrapper(request, 8192);
		filterChain.doFilter(wrapped, response);
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
		// 特定の拡張子を除外
		return ACCESS_LOG_EXCLUDE_PATTERN.matcher(request.getRequestURI()).find();
	}
}

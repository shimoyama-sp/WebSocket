package com.example.websocket.server.chat.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import com.example.websocket.server.chat.handler.CookieHandshakeInterceptor;

import lombok.Setter;

@Configuration
@EnableWebSocket
@ConfigurationProperties(prefix = "chat")
public class ChatWebSocketConfig implements WebSocketConfigurer {

	private static final Logger logger = LoggerFactory.getLogger(ChatWebSocketConfig.class);

	private final ApplicationContext context;

	public ChatWebSocketConfig(ApplicationContext context) {
		this.context = context;
	}

	/**
	 * Endpoint と Handler の組み合わせ<br>
	 * <br>
	 * 複数の endpoint が必要になるとは思わないが、練習ということで。
	 */
	@Setter
	private List<EndpointConfig> wsList;

	@Override
	public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {

		wsList.forEach(e -> {
			registry.addHandler(getHandler(e.handler), e.endpoint)
					.addInterceptors(new CookieHandshakeInterceptor())
					.setAllowedOrigins("*");
		});
	}

	/**
	 * Endpoint を処理するための Handler を取り出す。<br>
	 * <br>
	 * @param handlerName
	 * @return
	 */
	private WebSocketHandler getHandler(String handlerName) {
		return context.getBean(handlerName, WebSocketHandler.class);
	}

	/**
	 * Endpoint と Handler のペア
	 */
	public record EndpointConfig(String endpoint, String handler) {
	}
}
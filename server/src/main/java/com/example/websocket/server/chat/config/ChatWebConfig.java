package com.example.websocket.server.chat.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.example.websocket.server.chat.server.intercepter.ChatAccessLogInterceptor;

@Configuration
@ConfigurationProperties(prefix = "chat")
public class ChatWebConfig implements WebMvcConfigurer {

	private final ApplicationContext context;

	private final ChatAccessLogInterceptor chatAccessLogInterceptor;
	
	public ChatWebConfig(ApplicationContext context, ChatAccessLogInterceptor chatAccessLogInterceptor) {
		this.context = context;
		this.chatAccessLogInterceptor = chatAccessLogInterceptor;
	}
	
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		
		// ログインは除外する
		registry.addInterceptor(chatAccessLogInterceptor)
				.addPathPatterns("/api/chat/**")
				.excludePathPatterns("/api/chat/login");
	}

}

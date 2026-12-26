package com.example.websocket.mock.config;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.example.websocket.mock.dto.UserDto;

import lombok.Getter;
import lombok.Setter;

@Configuration

@ConfigurationProperties(prefix = "auth")
public class AuthConfig implements WebMvcConfigurer {
	
	private static final Logger logger = LoggerFactory.getLogger(AuthConfig.class);
	
	@Setter
	@Getter
	private List<UserDto> users = new ArrayList<>();
	
	@Setter
	@Getter
	private String appName;
	
	@Bean("authUsers")
    public List<UserDto> authUsers() {
        return this.users;
    }
	
	private final ApplicationContext context;

	public AuthConfig(ApplicationContext context) {
		this.context = context;
	}
}

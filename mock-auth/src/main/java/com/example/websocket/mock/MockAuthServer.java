package com.example.websocket.mock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MockAuthServer {
	
	private static final Logger logger = LoggerFactory.getLogger(MockAuthServer.class);
	
	public static void main(String[] args) {

		SpringApplication.run(MockAuthServer.class, args);
	}
}
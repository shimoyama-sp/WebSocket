package com.example.websocket.server.chat.component;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class AuthRequestComponent {

	private static final Logger logger = LoggerFactory.getLogger(AuthRequestComponent.class);
	
	private final ObjectMapper objectMapper = new ObjectMapper();
	
	/**
	 * ユーザ名を取り出す。<br>
	 * <br>
	 * TODO 取り出したい情報により戻り値をカスタマイズする
	 * @param token
	 * @return
	 * @throws IOException
	 * @throws InterruptedException
	 */
	public String fetchUserName(String token) throws IOException, InterruptedException {
		String encodedToken = URLEncoder.encode(token, StandardCharsets.UTF_8);
		URI uri = URI.create("http://localhost:9090/auth/user?token=" + encodedToken);

		HttpClient httpClient = HttpClient.newBuilder()
		        .connectTimeout(Duration.ofSeconds(3))
		        .build();
		
		HttpRequest request = HttpRequest.newBuilder()
		        .uri(uri)
		        .timeout(Duration.ofSeconds(5))
		        .GET()
		        .build();

		HttpResponse<String> response = httpClient.send(
		        request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
		
		if (response.statusCode() != 200) {
	        throw new RuntimeException("認証サーバエラー: status=" + response.statusCode());
	    }

	    String body = response.body();
	    if (body == null || body.isBlank()) {
	        throw new RuntimeException("レスポンスボディが空");
	    }

	    JsonNode root = objectMapper.readTree(body);
	    JsonNode nameNode = root.get("name");
	    if (nameNode == null || nameNode.isNull() || nameNode.asText().isBlank()) {
	        throw new RuntimeException("name が取得できない: " + body);
	    }

	    return nameNode.asText();
	}
}

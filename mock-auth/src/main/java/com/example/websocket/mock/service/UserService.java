package com.example.websocket.mock.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.example.websocket.mock.controller.response.UserResponse;
import com.example.websocket.mock.dto.UserDto;

@Service
public class UserService {

	private static final Logger logger = LoggerFactory.getLogger(UserService.class);

	/**
	 * キー：ユーザ ID、値：ユーザ情報
	 */
	private Map<String, UserDto> userMap = new ConcurrentHashMap<>();

	/**
	 * キー：トークン、値：ユーザ情報
	 */
	private Map<String, UserDto> tokenMap = new ConcurrentHashMap<>();

	public UserService(@Qualifier("authUsers") List<UserDto> users) {
		userMap = users.stream().collect(Collectors.toMap(u -> u.getId(), u -> u));
		
		logger.info("user = {}", userMap);
	}

	/**
	 * 認証処理を行う。<br>
	 * <br>
	 * 認証できた場合はトークンを発行する。<br>
	 * <br>
	 * @param id
	 * @param password
	 * @return 認証できた場合は作成したトークンを返す。失敗した場合は null を返す。
	 */
	public String authentication(String id, String password) {
		boolean isAuth = userMap.containsKey(id) ? Objects.equals(userMap.get(id).getPassword(), password) : false;
		String token = null;

		if (isAuth) {
			// 認証出来たらトークンを作成しておく
			token = UUID.randomUUID().toString();
			UserDto dto = userMap.get(id);

			// 古いトークンを削除
			if (StringUtils.hasLength(dto.getToken())) {
				tokenMap.remove(token);
			}

			// 新しいトークンをセット
			dto.setToken(token);
			dto.setLastUpdatetime(LocalDateTime.now());

			tokenMap.put(token, userMap.get(id));
		}

		return token;
	}

	/**
	 * トークンに紐づくユーザ情報を取り出す。<br>
	 * <br>
	 * @param token
	 * @return 該当ユーザが存在しない場合は null を返す
	 */
	public UserResponse findUserInfo(String token) {
		UserDto dto = tokenMap.get(token);
		
		if(Objects.isNull(dto)) {
			return null;
		}
		
		UserResponse response = new UserResponse();
		response.setSub(dto.getId());
		response.setName(dto.getName());
		
		return response;
	}
}

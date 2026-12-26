package com.example.websocket.mock.controller;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.websocket.mock.controller.request.LoginRequest;
import com.example.websocket.mock.controller.response.UserResponse;
import com.example.websocket.mock.service.UserService;

/**
 * ダミーの認証用サーバ<br>
 * <br>
 */
@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = {"http://localhost", "https://localhost"}, allowCredentials = "true")
public class AuthController {

	private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
	
	@Autowired
	private UserService userService;

	/**
	 * ログイン処理を行う。<br>
	 * <br>
	 * @return
	 */
	@PostMapping("/login")
	public ResponseEntity<Void> login(@RequestBody LoginRequest login) {
		
		logger.info("login user = {}", login.getId());
		
		// 適当に認証して、ユーザ情報とトークンを紐づける
		// トークンは常に最新化する
		// 同一ユーザの場合、古いトークンは削除する
		String token = userService.authentication(login.getId(), login.getPassword());
		
		if(Objects.isNull(token)) {
			// 認証失敗
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		
		// ResponseCookieの生成
		ResponseCookie cookie = ResponseCookie.from("session_token", token)
				.httpOnly(true) // JavaScriptからのアクセスを禁止（XSS対策）
				.secure(true) // HTTPS通信時のみ送信
				.path("/") // 有効なパス
				//.maxAge(3600) // 有効期限（秒）※削除したい場合は 0 を指定
				.sameSite("Lax") // CSRF対策（クロスオリジンなら "None" + secure(true)）
				.build();

		logger.debug("cookie token = {}", token);
		
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, cookie.toString())
				.body(null);
	}
	
	@GetMapping("/user")
	public ResponseEntity<UserResponse> user(@RequestParam("token") String token){
		UserResponse user = userService.findUserInfo(token);
		
		logger.debug("user : token = {}", token);
		
		if(Objects.isNull(user)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		logger.debug("user = {}", user);
		return ResponseEntity.ok()
				.body(user);
	}
	
	@GetMapping("/logout")
	public ResponseEntity<Void> logout(@CookieValue(name = "session_token", required = true) String token){
		// TODO REST API のログアウト処理を呼び出す
		
		// クッキーの削除
		ResponseCookie cookie = ResponseCookie.from("session_token", token)
				.httpOnly(true) // JavaScriptからのアクセスを禁止（XSS対策）
				.secure(true) // HTTPS通信時のみ送信
				.path("/") // 有効なパス
				.maxAge(0) // 有効期限（秒）※削除したい場合は 0 を指定
				.sameSite("Lax") // CSRF対策（クロスオリジンなら "None" + secure(true)）
				.build();
		
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, cookie.toString())
				.body(null);
	}
}

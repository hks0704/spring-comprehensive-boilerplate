package com.example.template.global.jwt.interceptor;

import java.util.Map;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import com.example.template.global.jwt.JwtTokenProvider;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * STOMP 연결 시
 * HttpOnly 쿠키 기반 jwt 토큰을 활용한 인증에 사용됨
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtHandShakeInterceptor implements HandshakeInterceptor {

	private final JwtTokenProvider jwtTokenProvider;

	private static final String ACCESS_TOKEN = "accessToken";


	@Override
	public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler,
		Map<String, Object> attributes) throws Exception {
		if (request instanceof ServletServerHttpRequest servletRequest) {
			HttpServletRequest req = servletRequest.getServletRequest();

			if (req.getCookies() != null) {
				for (Cookie cookie : req.getCookies()) {
					if (ACCESS_TOKEN.equals(cookie.getName())) {
						String token = cookie.getValue();

						if (jwtTokenProvider.validateToken(token)) {
							attributes.put(ACCESS_TOKEN, token);
							log.info("✅ WebSocket Handshake 인증 성공");
							return true;
						}
					}
				}
			}
		}

		log.warn("❌ WebSocket Handshake 인증 실패");
		return false;
	}

	@Override
	public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler,
		Exception exception) {

	}
}

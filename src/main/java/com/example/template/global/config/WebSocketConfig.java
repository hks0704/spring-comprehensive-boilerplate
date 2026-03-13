package com.example.template.global.config;

import static org.springframework.messaging.simp.stomp.StompCommand.*;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import com.example.template.global.handler.StompHandler;
import com.example.template.global.jwt.JwtTokenProvider;
import com.example.template.global.jwt.interceptor.JwtHandShakeInterceptor;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

	private final CorsProperties corsProperties;

	private final JwtHandShakeInterceptor jwtHandShakeInterceptor;
	private final JwtTokenProvider jwtTokenProvider;

	private static final String ACCESS_TOKEN = "accessToken";

	// 하나의 클라이언트에서 다른 클라이언트로 메시지를 라우팅 할 때 사용될 메시지 브로커 설정
	@Override
	public void configureMessageBroker(MessageBrokerRegistry config) {
		config.enableSimpleBroker("/ws/sub");
		config.setApplicationDestinationPrefixes("/ws/pub");
	}

	// 클라이언트에서 웹소켓 서버에 접속할 때 사용할 엔드포인트 등록
	@Override
	public void registerStompEndpoints(StompEndpointRegistry registry) {
		registry.addEndpoint("/ws/socket/connect")
			.addInterceptors(jwtHandShakeInterceptor)
			.setAllowedOriginPatterns(corsProperties.getAllowedOrigins().toArray(String[]::new))
			.withSockJS(); // 웹소켓을 지원하지 않는 경우 프론트 환경에서 SockJS을 사용함 (/ws로 접속하면 SockJS를 통해 웹소켓 연결)
	}

	// 클라이언트에서 서버로 향하는 요청을 중간에 가로채는 인터셉터 등록
	@Override
	public void configureClientInboundChannel(ChannelRegistration registration) {
		registration.interceptors(new ChannelInterceptor() {
			@Override
			public Message<?> preSend(Message<?> message, MessageChannel channel) {
				StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

				if (accessor.getCommand() == CONNECT) {
					String token = (String) accessor.getSessionAttributes().get(ACCESS_TOKEN);

					Authentication auth = jwtTokenProvider.getAuthentication(token);
					accessor.setUser(auth);
				}
				return message;

			}
		});
	}
}

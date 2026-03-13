package com.example.template.global.handler;

import static org.springframework.messaging.simp.stomp.StompCommand.*;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import com.example.template.global.jwt.JwtTokenProvider;
import com.example.template.global.jwt.error.exception.InvalidTokenException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
@Order(Ordered.HIGHEST_PRECEDENCE + 99) // 우선순위 설정(security filter 보다는 높게, 최고 우선순위 보다는 낮게)
public class StompHandler implements ChannelInterceptor {
	private final JwtTokenProvider jwtTokenProvider;

	// 웹소켓 메시지를 처리하기 전에 실행되는 메서드
	@Override
	public Message<?> preSend(Message<?> message, MessageChannel channel) {
		StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
		log.info("COMMAND: {}", accessor.getCommand());

		if (accessor.getCommand() == SEND || accessor.getCommand() == SUBSCRIBE) {
			if (accessor.getUser() == null) {
				throw InvalidTokenException.EXCEPTION;
			}
		}

		return message;
	}

}

package com.example.template.global.listener;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import lombok.RequiredArgsConstructor;

/**
 * 예기치 못한 세션 종료 발생시 자동 호출
 */
@Component
@RequiredArgsConstructor
public class WebSocketEventListener {

	@EventListener
	public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
		// 프로젝트 상황에 맞게 구현
	}
}

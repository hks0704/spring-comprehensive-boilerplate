package com.example.template;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@Tag(name = "WebSocket", description = "STOMP 웹소켓 관련 API")
@Slf4j
@Controller
public class WebSocketController {

	// private final MessageService messageService;

	@MessageMapping("/test")
	@SendTo("/ws/sub/test")
	public String message(String message) {
		log.info("소켓 요청응답 테스트 성공");
		log.info("message = {}", message);
		return message;
	}

}

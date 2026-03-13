package com.example.template.domain.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.template.domain.auth.dto.request.LoginRequestDto;
import com.example.template.domain.auth.dto.request.UserCreateRequestDto;
import com.example.template.domain.auth.service.AuthService;

import io.lettuce.core.output.VoidOutput;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Validated // 추후 선택적으로 적용
@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "인증 관련 API")
public class AuthController {
	private final AuthService authService;

	@Operation(summary = "회원 가입")
	@PostMapping("/signup")
	public ResponseEntity<Void> signUp(@RequestBody @Valid UserCreateRequestDto dto) {
		log.debug("POST /api/v1/auth/signup");
		authService.signUp(dto);
		return ResponseEntity.noContent().build();
	}

	@Operation(summary = "OAuth2가 아닌 일반 로그인")
	@PostMapping("/login")
	public ResponseEntity<Void> login(@RequestBody @Valid LoginRequestDto dto, HttpServletResponse response) {
		log.debug("POST /api/v1/auth/login");
		authService.login(dto, response);
		return ResponseEntity.noContent().build(); // 헤더에 쿠키 추가는 Service Layer에서 처리
	}

	/**
	 * 토큰 재발급 (쿠키 자동 전송)
	 */
	@PostMapping("/reissue")
	public ResponseEntity<Void> reissueToken(
		@CookieValue("refreshToken") String refreshToken,
		@CookieValue(value = "accessToken", required = false) String accessToken,
		HttpServletResponse response
	) {
		authService.reissueAccessToken(accessToken, refreshToken, response);
		return ResponseEntity.noContent().build();
	}


	@PostMapping("/logout")
	public ResponseEntity<Void> logout(
		@CookieValue(value = "accessToken", required = false) String accessToken,
		@CookieValue(value = "refreshToken", required = false) String refreshToken,
		HttpServletResponse response
	) {
		authService.logout(accessToken, refreshToken, response);
		return ResponseEntity.ok().build();
	}

}

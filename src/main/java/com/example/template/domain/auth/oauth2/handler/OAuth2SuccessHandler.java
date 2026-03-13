package com.example.template.domain.auth.oauth2.handler;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.example.template.domain.auth.dto.response.TokenResponseDto;
import com.example.template.domain.auth.oauth2.principal.CustomOAuth2User;
import com.example.template.domain.auth.service.AuthService;
import com.example.template.global.jwt.JwtTokenProvider;
import com.example.template.global.jwt.claims.JwtClaimsSource;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

	private final AuthService authService;
	private final RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();


	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
		Authentication authentication) throws IOException, ServletException {

		CustomOAuth2User oAuth2User = (CustomOAuth2User) authentication.getPrincipal();

		JwtClaimsSource source = oAuth2User.toJwtClaimsSource();

		authService.socialLogin(source, response);

		redirectStrategy.sendRedirect(
			request, response, "http://localhost:8080/frontend/login/success"); // 임시 프론트엔드 URL

		// // 1. Access Token 발급
		// // 2. Refresh Token 발급
		// // 3. Refresh Token → Redis 저장
		// // 4. Refresh Token → HttpOnly Cookie
		// // 5. Access Token 응답 바디(Authorization Header 또는 메모리에 저장)
		// // 리다이렉트 결정
		// // 로그아웃 시, Redis 삭제 및 쿠키 만료
	}
}

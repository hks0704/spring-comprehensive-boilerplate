package com.example.template.global.jwt.filter;

import java.io.IOException;
import java.util.Arrays;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.template.domain.auth.service.TokenRedisService;
import com.example.template.global.jwt.JwtTokenProvider;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
	private final JwtTokenProvider jwtTokenProvider;
	private final TokenRedisService tokenRedisService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
		FilterChain filterChain) throws ServletException, IOException {
		String accessToken = jwtTokenProvider.resolveTokenFromCookie(request, "accessToken");
		if (accessToken != null) {
			if (jwtTokenProvider.validateToken(accessToken) && !tokenRedisService.isBlacklisted(accessToken)) {
				// 토큰이 유효하면 Authentication 객체를 가지고 와서 SecurityContext에 저장
				Long userId = jwtTokenProvider.getUserId(accessToken);
				// UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
				// 	userId,
				// 	null,
				// 	Arrays.asList(new SimpleGrantedAuthority("ROLE_USER"))
				// );
				Authentication authentication = jwtTokenProvider.getAuthentication(accessToken);
				SecurityContextHolder.getContext().setAuthentication(authentication);
			} else {
				// 토큰이 유효하지 않으면 401 (더이상 필터 처리 X)
				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				return;
			}
		}
		filterChain.doFilter(request, response);
	}

}

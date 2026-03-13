package com.example.template.domain.auth.service;

import com.example.template.domain.auth.dto.request.LoginRequestDto;
import com.example.template.domain.auth.dto.request.UserCreateRequestDto;
import com.example.template.domain.auth.dto.response.TokenResponseDto;
import com.example.template.global.jwt.claims.JwtClaimsSource;

import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {
	void signUp(UserCreateRequestDto dto);

	void login(LoginRequestDto dto, HttpServletResponse response);

	void logout(String accessToken, String refreshToken, HttpServletResponse response);

	void reissueAccessToken(String accessToken, String refreshToken, HttpServletResponse response);

	void socialLogin(JwtClaimsSource claimsSource, HttpServletResponse response);

}

package com.example.template.global.jwt.error.exception;

import org.springframework.http.HttpStatus;

import com.example.template.global.error.BaseErrorCode;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum JwtErrorCode implements BaseErrorCode {

	TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "TOKEN401_1", "만료된 토큰입니다."),
	TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "TOKEN401_2", "유효한 토큰 형식이 아닙니다."),
	HEADER_NO_TOKEN(HttpStatus.BAD_REQUEST, "TOKEN400_1", "쿠키가 비어있습니다."),
	TOKEN_UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "TOKEN401_3", "인증이 필요합니다."),
	REFRESH_TOKEN_MISSING(HttpStatus.BAD_REQUEST, "TOKEN400_2", "쿠키에 리프레쉬 토큰이 존재하지 않습니다.");

	// Auth
	// FORBIDDEN(HttpStatus.FORBIDDEN, "A004", "권한이 없습니다"),

	private final HttpStatus status;
	private final String code;
	private final String message;
}

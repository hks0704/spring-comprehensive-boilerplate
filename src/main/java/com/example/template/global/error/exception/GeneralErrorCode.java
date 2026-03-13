package com.example.template.global.error.exception;

import org.springframework.http.HttpStatus;

import com.example.template.global.error.BaseErrorCode;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum GeneralErrorCode implements BaseErrorCode {

	// Common

	BAD_REQUEST_400(HttpStatus.BAD_REQUEST, "COMMON400", "잘못된 요청입니다"),

	UNAUTHORIZED_401(HttpStatus.UNAUTHORIZED, "COMMON401_1", "인증이 필요합니다"),

	INVALID_ENDPOINT_OR_REQUEST_401(HttpStatus.UNAUTHORIZED, "COMMON401_2", "잘못된 요청 혹은 로그인이 필요한 엔드포인트입니다."),

	FORBIDDEN_403(HttpStatus.FORBIDDEN, "COMMON403", "접근이 금지되었습니다"),

	NOT_FOUND_404(HttpStatus.NOT_FOUND, "COMMON404", "요청한 자원을 찾을 수 없습니다"),

	INTERNAL_SERVER_ERROR_500(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON500", "서버 오류가 발생했습니다"),


	INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST,"C003", "입력값이 올바르지 않습니다."),



	// User
	USER_INVALID_PASSWORD(HttpStatus.FORBIDDEN, "U001", "비밀번호가 일치하지 않습니다."),
	USER_NOT_FOUND(HttpStatus.NOT_FOUND, "U002", "사용자를 찾을 수 없습니다"),
	USER_DUPLICATED_EMAIL(HttpStatus.CONFLICT, "U003", "이미 가입된 이메일입니다."),
	USER_DUPLICATED_NAME(HttpStatus.CONFLICT, "U004", "이미 사용중인 이름입니다."),
	INVALID_USERNAME_LENGTH(HttpStatus.BAD_REQUEST, "U005","이름 길이 오류"),

	// ARTICLE
	ARTICLE_NOT_FOUND(HttpStatus.NOT_FOUND, "T001", "게시글을 찾을 수 없습니다");

	private final HttpStatus status;
	private final String code;
	private final String message;
}


//INVALID_PASSWORD_FORMAT(HttpStatus.BAD_REQUEST, "비밀번호 형식 오류"),
//INVALID_USERNAME_LENGTH(HttpStatus.BAD_REQUEST, "이름 길이 오류");

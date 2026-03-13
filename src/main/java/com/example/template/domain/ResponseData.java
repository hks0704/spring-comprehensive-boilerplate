package com.example.template.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Getter;

/**
 * 공통 API 응답 포맷
 * - 모든 Controller 응답을 일관된 구조로 반환
 * - null 필드는 직렬화 시 제외됨 (JsonInclude)
 */
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseData<T> {
	private final String status;
	private final String message;
	private final T data;

	public ResponseData(ResponseStatus status, String message, T data) {
		this.status = status.value();
		this.message = message;
		this.data = data;
	}

	// ✅ 성공 응답
	public static <T> ResponseData<T> success() {
		return new ResponseData<>(ResponseStatus.SUCCESS, "The request has been processed successfully.", null);
	}

	public static <T> ResponseData<T> success(T data) {
		return new ResponseData<>(ResponseStatus.SUCCESS, "The request has been processed successfully.", data);
	}

	public static <T> ResponseData<T> success(String message, T data) {
		return new ResponseData<>(ResponseStatus.SUCCESS, message, data);
	}

	// ⚠️ 실패 응답
	public static <T> ResponseData<T> failure(String message) {
		return new ResponseData<>(ResponseStatus.FAILURE, message, null);
	}

	// ⚠️ 서버 에러 응답
	public static <T> ResponseData<T> error(String message) {
		return new ResponseData<>(ResponseStatus.ERROR, message, null);
	}

	// 💡 사용자 정의 응답
	public static <T> ResponseData<T> custom(ResponseStatus status, String message, T data) {
		return new ResponseData<>(status, message, data);
	}
}

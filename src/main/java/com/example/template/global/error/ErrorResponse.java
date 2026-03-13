package com.example.template.global.error;

import org.springframework.http.ResponseEntity;

import com.example.template.global.error.exception.GeneralErrorCode;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ErrorResponse {
	private final Integer status;
	private final String code;
	private final String message;

	public static ResponseEntity<ErrorResponse> toResponseEntity(BaseErrorCode errorCode) {
		return ResponseEntity
			.status(errorCode.getStatus())
			.body(ErrorResponse.builder()
				.status(errorCode.getStatus().value())
				.code(errorCode.getCode())
				.message(errorCode.getMessage())
				.build()
			);
	}
}

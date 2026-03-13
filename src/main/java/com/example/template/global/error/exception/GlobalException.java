package com.example.template.global.error.exception;

import com.example.template.global.error.BaseErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class GlobalException extends RuntimeException {
	private BaseErrorCode errorCode;
	private String detailMessage;

	public GlobalException(BaseErrorCode errorCode, String detailMessage) {
		super(errorCode.getMessage());
		this.errorCode = errorCode;
		this.detailMessage = detailMessage;
	}
}

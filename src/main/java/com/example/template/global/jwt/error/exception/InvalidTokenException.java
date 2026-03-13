package com.example.template.global.jwt.error.exception;

import com.example.template.global.error.exception.GeneralErrorCode;
import com.example.template.global.error.exception.GlobalException;

public class InvalidTokenException extends GlobalException {
	public static final GlobalException EXCEPTION = new GlobalException();

	private InvalidTokenException() {
		super(JwtErrorCode.TOKEN_INVALID, JwtErrorCode.TOKEN_INVALID.getMessage());
	}
}

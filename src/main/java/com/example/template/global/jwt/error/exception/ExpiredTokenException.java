package com.example.template.global.jwt.error.exception;

import com.example.template.global.error.exception.GeneralErrorCode;
import com.example.template.global.error.exception.GlobalException;

public class ExpiredTokenException extends GlobalException {
	public static final GlobalException EXCEPTION = new GlobalException();

	private ExpiredTokenException() {
		super(JwtErrorCode.TOKEN_EXPIRED, JwtErrorCode.TOKEN_EXPIRED.getMessage());
	}
}

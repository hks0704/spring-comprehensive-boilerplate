package com.example.template.global.jwt.error.exception;

import com.example.template.global.error.exception.GeneralErrorCode;
import com.example.template.global.error.exception.GlobalException;

public class UnauthorizedException extends GlobalException {
	public static final GlobalException EXCEPTION = new GlobalException();

	private UnauthorizedException() {
		super(JwtErrorCode.TOKEN_UNAUTHORIZED, JwtErrorCode.TOKEN_UNAUTHORIZED.getMessage());
	}
}

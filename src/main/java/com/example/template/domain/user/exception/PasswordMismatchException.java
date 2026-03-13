package com.example.template.domain.user.exception;

import com.example.template.global.error.exception.GeneralErrorCode;
import com.example.template.global.error.exception.GlobalException;

public class PasswordMismatchException extends GlobalException {
	public static final GlobalException EXCEPTION = new PasswordMismatchException();

	private PasswordMismatchException() {
		super(GeneralErrorCode.USER_INVALID_PASSWORD, GeneralErrorCode.USER_INVALID_PASSWORD.getMessage());
	}
}

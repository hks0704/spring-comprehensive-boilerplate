package com.example.template.domain.user.exception;

import com.example.template.global.error.exception.GeneralErrorCode;
import com.example.template.global.error.exception.GlobalException;

public class UserNotFoundException extends GlobalException {
	public static final GlobalException EXCEPTION = new UserNotFoundException();

	private UserNotFoundException() {
		super(GeneralErrorCode.USER_NOT_FOUND, GeneralErrorCode.USER_NOT_FOUND.getMessage());
	}
}

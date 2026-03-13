package com.example.template.domain.user.exception;

import com.example.template.global.error.exception.GeneralErrorCode;
import com.example.template.global.error.exception.GlobalException;

public class DuplicatedUserNameException extends GlobalException {
	public static final GlobalException EXCEPTION = new DuplicatedUserNameException();

	private DuplicatedUserNameException() {
		super(GeneralErrorCode.USER_DUPLICATED_NAME, GeneralErrorCode.USER_DUPLICATED_NAME.getMessage());
	}
}

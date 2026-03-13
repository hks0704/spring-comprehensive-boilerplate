package com.example.template.domain.user.exception;

import com.example.template.global.error.exception.GeneralErrorCode;
import com.example.template.global.error.exception.GlobalException;

public class DuplicatedUserEmailException extends GlobalException {
	public static final GlobalException EXCEPTION = new DuplicatedUserEmailException();

	private DuplicatedUserEmailException() {
		super(GeneralErrorCode.USER_DUPLICATED_EMAIL, GeneralErrorCode.USER_DUPLICATED_EMAIL.getMessage());
	}
}

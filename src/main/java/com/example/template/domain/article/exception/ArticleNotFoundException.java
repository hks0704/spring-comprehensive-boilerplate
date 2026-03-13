package com.example.template.domain.article.exception;

import com.example.template.global.error.exception.GeneralErrorCode;
import com.example.template.global.error.exception.GlobalException;

public class ArticleNotFoundException extends GlobalException {
	public static final GlobalException EXCEPTION = new ArticleNotFoundException();

	private ArticleNotFoundException() {
		super(GeneralErrorCode.ARTICLE_NOT_FOUND, GeneralErrorCode.ARTICLE_NOT_FOUND.getMessage());
	}
}

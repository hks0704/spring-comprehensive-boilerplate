package com.example.template.domain.article.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.template.domain.ResponseData;
import com.example.template.domain.article.model.dto.request.ArticleCreateRequestDto;
import com.example.template.domain.article.model.dto.response.ArticleResponseDto;
import com.example.template.domain.article.service.ArticleService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/article")
public class ArticleController {
	private final ArticleService articleService;

	@PostMapping("")
	public ResponseEntity<?> createArticle(@RequestBody ArticleCreateRequestDto requestDto) {
		log.info("POST /article body={}", requestDto); // SAMPLE

		// ArticleResponseDto responseDto = articleService
		ArticleResponseDto responseDto = null;
		return ResponseEntity.status(HttpStatus.CREATED).body(ResponseData.success("게시글 생성 완료", responseDto));
	}
}

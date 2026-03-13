package com.example.template.global.model.dto.request;

import com.example.template.global.enums.FileCategory;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PresignedUrlRequestDto {
	private FileCategory fileCategory;
	private String fileName;
	private String contentType; // png, txt...
}

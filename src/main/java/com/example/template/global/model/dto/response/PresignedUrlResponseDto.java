package com.example.template.global.model.dto.response;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class PresignedUrlResponseDto {
	// client에서 파일을 업로드/다운로드 하는 실제 URL
	private String preSignedUrl;

	// S3내 식별자
	private String objectKey;

	// (선택) 최종적으로 접근할 수 있는 정적 URL
	private String accessUrl;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime expiredAt;

}

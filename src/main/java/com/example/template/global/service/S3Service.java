package com.example.template.global.service;

import com.example.template.global.model.dto.response.PresignedUrlResponseDto;

public interface S3Service {
	PresignedUrlResponseDto generateUploadPreSignedUrl(String folder, String originalFileName, String contentType);

	String generateViewPreSignedUrl(String key);

	void deleteFile(String fileUrl);
}

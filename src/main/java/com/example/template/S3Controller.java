package com.example.template;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.template.domain.ResponseData;
import com.example.template.global.model.dto.response.PresignedUrlResponseDto;
import com.example.template.global.model.dto.response.S3FileResponseDto;
import com.example.template.global.service.S3Service;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

// TODO: File IO 테스트를 위해 임시로 생성하고 확인 후 삭제
@Tag(name = "S3", description = "S3 관련 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/s3")
public class S3Controller {
	private final S3Service s3Service;

	@Operation(summary = "사용자의 요청을 받아서 업로드용 preSignedUrl을 발생하는 API")
	@GetMapping("/presigned-upload")
	public ResponseEntity<String> getPostS3Url(@RequestParam String folder, @RequestParam String fileName, @RequestParam(required = false) String contentType) {
		PresignedUrlResponseDto presignedUrl = s3Service.generateUploadPreSignedUrl(folder, fileName, contentType);
		return ResponseEntity.ok(presignedUrl.getPreSignedUrl());
	}

	@Operation(summary = "이미지에 해당하는 조회용 preSignedUrl을 클라이언트에 전달. 비공개 이미지 조회시 요청.")
	@GetMapping("/presigned-view")
	public ResponseEntity<String> getGetS3Url(@RequestParam String key) {
		String viewUrl = s3Service.generateViewPreSignedUrl(key);
		return ResponseEntity.ok(viewUrl);
	}

	@DeleteMapping("/file")
	@Operation(summary = "이미지 삭제 (서버가 직접 삭제 요청)")
	public ResponseEntity<Void> deleteImage(@RequestParam String imageUrl) {
		s3Service.deleteFile(imageUrl);
		return ResponseEntity.noContent().build();

	}

	@PostMapping("/upload")
	public ResponseEntity<ResponseData<?>> upload(@RequestParam("file")MultipartFile file) {
		return null;
	}
}

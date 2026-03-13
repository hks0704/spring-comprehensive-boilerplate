package com.example.template.global.service;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.template.global.model.dto.response.PresignedUrlResponseDto;

import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.awscore.presigner.PresignRequest;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

@Service
@RequiredArgsConstructor
public class S3ServiceImpl implements S3Service{

	private final S3Client s3Client;
	private final S3Presigner s3Presigner;

	@Value("${spring.jackson.time-zone}")
	private String timeZone;

	@Value("${cloud.aws.s3.bucket}")
	private String bucketName;

	@Value("${cloud.aws.s3.presigned-url.expiration-seconds}")
	private Long EXPIRATION_SECONDS;

	// S3에 File 업로드용 Presigend URL 발급 (PUT 방식)
	@Override
	public PresignedUrlResponseDto generateUploadPreSignedUrl(String folder, String originalFileName, String contentType) {
		// 고유한 파일 경로 생성
		String key = folder + "/" + UUID.randomUUID() + "-" + originalFileName;

		// S3에 업로드할 파일 요청 정보
		PutObjectRequest.Builder builder = PutObjectRequest.builder()
			.bucket(bucketName)
			.key(key);

		if (contentType != null) {
			builder.contentType(contentType);
		}

		PutObjectRequest objectRequest = builder.build();

		// Presigned URL 발급 요청
		PresignedPutObjectRequest presignedRequest = s3Presigner.presignPutObject(
			r -> r.putObjectRequest(objectRequest)
				.signatureDuration(Duration.ofSeconds(EXPIRATION_SECONDS))
		);

		String preSignedUrl = presignedRequest.url().toString(); // 프론트엔드에서 접근하는 URL

		// return presignedRequest.url().toString(); // 프론트엔드에서 접근하는 URL
		return PresignedUrlResponseDto.builder()
			.preSignedUrl(preSignedUrl)
			.objectKey("임시키값. 이후에 추출한 결과로 대체.")
			.accessUrl("임시키값. 이후에 추출한 결과로 대체.")
			.expiredAt(Instant.now().plus(Duration.ofSeconds(EXPIRATION_SECONDS)).atZone(ZoneId.of(timeZone)).toLocalDateTime())
			.build();

	}

	// S3에 있는 이미지 조회용 Presigned URL 발급 (GET 방식)
	@Override
	public String generateViewPreSignedUrl(String key) {
		// 조회 요청 정보 생성
		GetObjectRequest getObjectRequest = GetObjectRequest.builder()
			.bucket(bucketName)
			.key(key)
			.build();

		// Presigned GET URL 발급
		GetObjectPresignRequest getObjectPresignRequest = GetObjectPresignRequest.builder()
			.signatureDuration(Duration.ofMinutes(15))
			.getObjectRequest(getObjectRequest)
			.build();

		PresignedGetObjectRequest presignedGetObjectRequest = s3Presigner.presignGetObject(getObjectPresignRequest);

		return presignedGetObjectRequest.url().toString();
	}

	// S3에서 파일 삭제
	@Override
	public void deleteFile(String fileUrl) {
		String key = extractKeyFromUrl(fileUrl);

		s3Client.deleteObject(DeleteObjectRequest.builder()
				.bucket(bucketName)
				.key(key)
			.build());
	}

	// S3 URL 에서 key 값 추출
	private String extractKeyFromUrl(String url) {
		URI uri = URI.create(url);
		String path = uri.getPath();
		return path.substring(path.indexOf("/", 1) + 1);
	}

}

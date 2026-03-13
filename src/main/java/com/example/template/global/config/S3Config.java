package com.example.template.global.config;

import java.net.URI;
import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProviderChain;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

/**
 * 로컬, 배포 각각의 상황에 맞게 주석 설정 변경해서 사용
 */
@Configuration
public class S3Config {
	@Value("${cloud.aws.endpoint}")
	private String awsEndpoint;
	@Value("${cloud.aws.region.static}")
	private String region;

	@Value("${cloud.aws.credentials.accessKey}")
	private String AWS_ACCESS_KEY;
	@Value("${cloud.aws.credentials.secretKey}")
	private String AWS_SECRET_KEY;

	@Bean
	public AwsCredentialsProvider awsCredentialsProvider() {
		return AwsCredentialsProviderChain.builder()
			.reuseLastProviderEnabled(true)
			.credentialsProviders(Arrays.asList(
				DefaultCredentialsProvider.create(),
				StaticCredentialsProvider.create(AwsBasicCredentials.create(AWS_ACCESS_KEY, AWS_SECRET_KEY))
			))
			.build();
	}

	@Bean
	public S3Client s3Client() {
		return S3Client.builder()
			.endpointOverride(URI.create(awsEndpoint))
			.credentialsProvider(awsCredentialsProvider())
			.region(Region.of(region))
			.forcePathStyle(true) // MinIO 테스트를 위해 추가
			.build();
	}

	@Bean
	public S3Presigner s3Presigner() {
		return S3Presigner.builder()
			.region(Region.of(region))
			// .credentialsProvider(DefaultCredentialsProvider.create()) // AWS 설정
			.endpointOverride(URI.create(awsEndpoint))
			.credentialsProvider(awsCredentialsProvider()) // MinIO 설정
			.serviceConfiguration( // MinIO 설정
				S3Configuration.builder()
					.pathStyleAccessEnabled(true)
					.build()
			)
			.build();
	}
}

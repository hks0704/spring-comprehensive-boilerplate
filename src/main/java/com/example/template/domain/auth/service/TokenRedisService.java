package com.example.template.domain.auth.service;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import javax.swing.text.html.Option;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TokenRedisService {
	private final RedisTemplate<String, String> redisTemplate;

	private static final String REFRESH_TOKEN_PREFIX = "RT:";
	private static final String REFRESH_TOKEN_USER_ID_PREFIX = "RT_UID:";
	private static final String BLACKLIST_PREFIX = "BL:";

	private final Long refreshTokenValidationMs;

	public TokenRedisService(
		RedisTemplate<String, String> redisTemplate,
		@Value("${spring.jwt.refresh-expiration}") Long refreshTokenValidationMs
	) {
		this.redisTemplate = redisTemplate;
		this.refreshTokenValidationMs = refreshTokenValidationMs;
	}

	/**
	 * Refresh Token을 Redis에 저장한다.
	 * <p>
	 * TTL(Time To Live)을 설정하여 자동 만료되도록 한다.
	 * <p>
	 * Key   : RT:{refreshToken},
	 * Value : userId,
	 * TTL   : refreshToken 만료 시간
	 * @param userId 사용자 식별을 위한 고유 ID
	 * @param refreshToken 발급된 Refresh Token 값
	 */
	public void saveRefreshToken(Long userId, String refreshToken) {
		// 1. userId -> refreshToken (메인)
		redisTemplate.opsForValue().set(
			REFRESH_TOKEN_PREFIX + refreshToken,
			String.valueOf(userId),
			refreshTokenValidationMs,
			TimeUnit.MILLISECONDS
		);
		// 2. 보조 인덱스 설정
		redisTemplate.opsForValue().set(
			REFRESH_TOKEN_USER_ID_PREFIX + String.valueOf(userId),
			refreshToken,
			refreshTokenValidationMs,
			TimeUnit.MILLISECONDS
		);
	}

	/**
	 * RefreshToken을 기반으로 userId를 조회한다.
	 * (재발급 시 사용)
	 */
	public Optional<Long> getUserIdByRefreshToken(String refreshToken) {
		Object value = redisTemplate.opsForValue()
			.get(REFRESH_TOKEN_PREFIX + refreshToken);

		return Optional.ofNullable(value)
			.map(v -> Long.valueOf(v.toString()));
	}

	public Optional<String> getRefreshTokenByUserId(Long userId) {
		log.debug("userId 값을 가지고 RefreshToken 존재 여부를 확인");
		return Optional.ofNullable(
			redisTemplate.opsForValue().get(REFRESH_TOKEN_USER_ID_PREFIX + String.valueOf(userId))
		);
	}

	/**
	 * 사용자의 Refresh Token을 Redis에서 삭제한다. (로그아웃 / 재발급 시)
	 * <p>
	 * 주로 로그아웃 시 호출되며, Refresh Token을 제거함으로써
	 * 이후 토큰 재발급을 불가능하게 만든다.
	 *
	 * @param refreshToken 사용자의 RefreshToken
	 */
	public void deleteByRefreshToken(String refreshToken) {
		log.debug("delete existing refreshToken");
		Long userId = Long.valueOf(redisTemplate.opsForValue().get(REFRESH_TOKEN_PREFIX + refreshToken));
		if (userId != null) {
			redisTemplate.delete(REFRESH_TOKEN_PREFIX + refreshToken);
			redisTemplate.delete(REFRESH_TOKEN_USER_ID_PREFIX + String.valueOf(userId));
		}
	}


	/**
	 * Access Token을 블랙리스트로 등록한다.
	 * <p>
	 * 이미 발급된 Access Token을 즉시 무효화하기 위한 용도로 사용되며,
	 * Access Token의 남은 유효 시간만큼 TTL을 설정하여 Redis에 저장한다.
	 *
	 * @param accessToken 블랙리스트에 등록할 Access Token
	 * @param remainingTtl Access Token의 남은 유효 시간
	 */
	public void blacklistAccessToken(String accessToken, Duration remainingTtl) {
		redisTemplate.opsForValue().set(
			BLACKLIST_PREFIX + accessToken,
			"logout",
			remainingTtl
		);
	}

	/**
	 * 주어진 Access Token이 블랙리스트에 등록되어 있는지 확인한다.
	 *
	 * @param accessToken 검증 대상 Access Token
	 * @return 블랙리스트에 존재하면 true, 그렇지 않으면 false
	 */
	public boolean isBlacklisted(String accessToken) {
		return Boolean.TRUE.equals(
			redisTemplate.hasKey(BLACKLIST_PREFIX + accessToken)
		);
	}

	/**
	 * 사용자에 대한 모든 RefreshToken 무효화
	 * (탈취 탐지 시 강제 로그아웃)
	 */
	public void deleteAllByUserId(Long userId) {
		getRefreshTokenByUserId(userId)
			.ifPresent(this::deleteByRefreshToken);
	}
}

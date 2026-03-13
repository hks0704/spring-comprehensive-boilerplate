package com.example.template.domain.auth.service;

import java.time.Duration;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.template.domain.auth.dto.request.LoginRequestDto;
import com.example.template.domain.auth.dto.request.UserCreateRequestDto;
import com.example.template.domain.auth.dto.response.TokenResponseDto;
import com.example.template.domain.user.exception.DuplicatedUserEmailException;
import com.example.template.domain.user.exception.DuplicatedUserNameException;
import com.example.template.domain.user.exception.PasswordMismatchException;
import com.example.template.domain.user.exception.UserNotFoundException;
import com.example.template.domain.user.model.entity.User;
import com.example.template.domain.user.model.type.UserRole;
import com.example.template.domain.user.model.type.UserStatus;
import com.example.template.domain.user.repository.UserRepository;
import com.example.template.global.jwt.JwtTokenProvider;
import com.example.template.global.jwt.claims.JwtClaimsSource;
import com.example.template.global.jwt.claims.UserJwtClaims;
import com.example.template.global.jwt.error.exception.InvalidTokenException;
import com.example.template.global.util.MaskingUtil;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {
	private final UserRepository userRepository;
	private final JwtTokenProvider jwtTokenProvider;
	private final PasswordEncoder passwordEncoder;
	private final TokenRedisService tokenRedisService;

	@Override
	@Transactional
	public void signUp(UserCreateRequestDto dto) {
		String maskedEmail = MaskingUtil.maskEmail(dto.getEmail());

		log.info("Creating user email={}", maskedEmail);

		if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
			log.warn("Creating user failed - duplicated email={}", maskedEmail);
			throw DuplicatedUserEmailException.EXCEPTION;
		}
		if (userRepository.findByUserName(dto.getUserName()).isPresent()) {
			String maskedName = MaskingUtil.maskName(dto.getUserName());
			log.warn("Creating user failed - duplicated userName userName={}", maskedName);
			throw DuplicatedUserNameException.EXCEPTION;
		}

		User user = userRepository.save(dto.toEntity(passwordEncoder.encode(dto.getPassword())));
		log.info("Creating user success userId={}, email={}", user.getId(), maskedEmail);
		/**
		 * TODO: 동시성 문제 개선(Race Condition)
		 * if (userRepository.findByEmail(dto.getEmail()).isPresent())
		 * 중복 생성 방지를 위한 DB UNIQUE 제약 + 예외 변환 추가
		 * catch (DataIntegrityViolationException e) {
		 *	throw DuplicatedUserEmailException.EXCEPTION;
		 * }
		 * */
	}

	@Override
	@Transactional
	public void login(LoginRequestDto dto, HttpServletResponse response) {
		String maskedEmail = MaskingUtil.maskEmail(dto.getEmail());

		log.info("Login attempt email={}", maskedEmail);

		User user = userRepository.findByEmail(dto.getEmail())
			.orElseThrow(() -> {
				log.warn("Login failed - user not found email={}", maskedEmail);
				return UserNotFoundException.EXCEPTION;
			});

		if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
			log.warn("Login failed - password mismatch userId={}", user.getId());
			throw PasswordMismatchException.EXCEPTION;
		}

		log.debug("클레임 정보 추출");
		JwtClaimsSource claimsSource = UserJwtClaims.from(user);

		// RefreshToken 저장 (Redis)
		// 기존 RefreshToken이 존재하면 삭제한 후 저장
		// 1. 기존 RefreshToken 조회 (userId 기준)
		log.debug("STEP 1:");
		Optional<String> oldRefreshToken = tokenRedisService.getRefreshTokenByUserId(user.getId());

		// 2. 존재하면 기존 RT 삭제 (탈취 대응 핵심)
		log.debug("STEP 2:");
		oldRefreshToken.ifPresent(tokenRedisService::deleteByRefreshToken);

		// 3. 새 RT 생성
		log.debug("STEP 3:");
		String refreshToken = jwtTokenProvider.createRefreshToken(claimsSource);

		// 4. Redis 저장 (양방향)
		log.debug("STEP 4:");
		tokenRedisService.saveRefreshToken(user.getId(), refreshToken);

		// 쿠키 세팅
		ResponseCookie accessTokenCookie = jwtTokenProvider.createCookie("accessToken", claimsSource);
		ResponseCookie refreshTokenCookie = jwtTokenProvider.createCookie("refreshToken", claimsSource);

		response.addHeader(HttpHeaders.SET_COOKIE, accessTokenCookie.toString());
		response.addHeader(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString());

		log.info("Login success userId={}", user.getId());
	}

	@Override
	@Transactional
	public void socialLogin(JwtClaimsSource claimsSource, HttpServletResponse response) {
		log.info("Social login attempt provider={}, email={}",
			claimsSource.getProvider(),
			MaskingUtil.maskEmail(claimsSource.getEmail())
		);

		User user = userRepository
			.findByEmail(claimsSource.getEmail())
			.orElseGet(() -> createSocialUser(claimsSource));

		if (user.getStatus() == UserStatus.PENDING) {
			// 온보딩 전용 토큰 or 플래그
			// 추가정보 입력 + 약관 동의 프론트 페이지와 연결
			// "onboardingRequired": true
		}

		JwtClaimsSource source = UserJwtClaims.from(user);

		tokenRedisService.getRefreshTokenByUserId(user.getId())
			.ifPresent(tokenRedisService::deleteByRefreshToken);

		String refreshToken = jwtTokenProvider.createRefreshToken(source);
		tokenRedisService.saveRefreshToken(user.getId(), refreshToken);

		ResponseCookie accessCookie = jwtTokenProvider.createCookie("accessToken", source);
		ResponseCookie refreshCookie = jwtTokenProvider.createCookie("refreshToken", source);

		response.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());
		response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());

		/*
		// JWT
		* {
			"sub": "123",
			"role": "GUEST",
			"status": "PENDING"
		}
		* */
		log.info("Social login success userId={}", user.getId());

	}

	@Override
	@Transactional
	public void logout(String accessToken, String refreshToken, HttpServletResponse response) {

		// RefreshToken 삭제(로그아웃의 핵심)
		// 1. RefreshToken이 있는 경우에만 삭제
		if (refreshToken != null) {
			tokenRedisService.deleteByRefreshToken(refreshToken);
		} else {
			log.info("RefreshToken 없이 로그아웃 요청됨");
		}

		// 2. 헤더 토큰 쿠키 만료는 항상 수행 (idempotent)
		jwtTokenProvider.expireAll(response);

		// 3. AccessToken 없으면 여기서 종료
		if (accessToken == null) {
			log.info("AccessToken 없이 로그아웃 처리됨");
			return;
		}

		// 4. AccessToken이 있는 경우에만 블랙리스트 처리
		Claims claims = jwtTokenProvider.parseClaims(accessToken);
		Date expiration = claims.getExpiration();

		long remainingExpiration = expiration.getTime() - System.currentTimeMillis();

		// AccessToken Blacklist 저장
		if (remainingExpiration > 0) {
			tokenRedisService.blacklistAccessToken(accessToken, Duration.ofMillis(remainingExpiration));
		}
	}

	private User createSocialUser(JwtClaimsSource claimsSource) {
		log.info("Creating social user provider={}, email={}",
			claimsSource.getProvider(),
			MaskingUtil.maskEmail(claimsSource.getEmail())
		);

		// 소셜로그인의 경우 비밀번호를 임의의 사용불가 값으로 채운다
		String encodedDummyPassword = passwordEncoder.encode(UUID.randomUUID().toString());

		User user = User.builder()
			// .email(claimsSource.getEmail())
			.email(claimsSource.getEmail()==null?"dummy@kakao.com":claimsSource.getEmail()) // 카카오 정책상 변경
			.userName(generateSocialUsername(claimsSource))
			.password(encodedDummyPassword) // OAuth 유저는 비밀번호 없음
			.provider(claimsSource.getProvider())
			.role(UserRole.USER)
			.status(UserStatus.ACTIVE)
			.build();

		return userRepository.save(user);
	}

	@Override
	public void reissueAccessToken(String accessToken, String refreshToken, HttpServletResponse response) {
		// 1. RefreshToken 자체 검증
		if (!jwtTokenProvider.validateToken(refreshToken)) {
			throw InvalidTokenException.EXCEPTION;
		}
		// 2. Redis에서 refreshToken 존재 확인 + userId 획득
		Optional<Long> userIdOpt = tokenRedisService.getUserIdByRefreshToken(refreshToken);

		if (userIdOpt.isEmpty()) {
			// ❗ 이미 폐기된 RT 재사용 → 탈취 의심
			log.warn("[SECURITY] RefreshToken reuse detected. token={}", refreshToken);
			// 이후:
			// - Slack 알림
			// - 계정 잠금
			// - 재로그인 요구
			log.warn("RefreshToken reuse detected");
			throw InvalidTokenException.EXCEPTION;
		}

		Long userId = userIdOpt.get();

		// 3. 사용자 조회 (DB)
		User user = userRepository.findById(userId)
			.orElseThrow(() -> UserNotFoundException.EXCEPTION);

		// 4. JwtClaimsSource 구성
		JwtClaimsSource claims = UserJwtClaims.from(user);

		// 5. 기존 RefreshToken 폐기 (Rotation 핵심)
		tokenRedisService.deleteByRefreshToken(refreshToken);

		// 6. 새 RefreshToken 발급 + 저장
		String newRefreshToken = jwtTokenProvider.createRefreshToken(claims);
		tokenRedisService.saveRefreshToken(userId, newRefreshToken);

		// 7. 쿠키 세팅
		ResponseCookie accessCookie = jwtTokenProvider.createCookie("accessToken", claims);
		ResponseCookie refreshCookie = jwtTokenProvider.createCookie("refreshToken", claims);
		response.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());
		response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());

	}

	private TokenResponseDto issueToken(JwtClaimsSource source) {
		return new TokenResponseDto(
			jwtTokenProvider.createAccessToken(source),
			jwtTokenProvider.createRefreshToken(source)
		);
	}

	// 충돌을 방지하는 username 생성
	private String generateSocialUsername(JwtClaimsSource claimsSource) {
		log.info("Provider 정보:{}",claimsSource.getProvider().name().toLowerCase());
		log.info("Subject 정보:{}", claimsSource.getSubject());
		return claimsSource.getProvider().name().toLowerCase()
			+ "_" + claimsSource.getSubject();
		// 정책상 카카오에서 이메일 정보를 사용할 수 없음
		// return claimsSource.getProvider().name().toLowerCase()
		// 	+ "_" + claimsSource.getEmail().split("@")[0];
	}
}

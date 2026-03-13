package com.example.template.global.jwt;

import java.security.Key;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpCookie;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import com.example.template.domain.user.model.type.UserRole;
import com.example.template.global.jwt.claims.JwtClaimsSource;
import com.example.template.global.jwt.error.exception.ExpiredTokenException;
import com.example.template.global.jwt.error.exception.InvalidTokenException;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Header;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class JwtTokenProvider {

	@Value("${spring.jwt.secret}")
	private String SECRET_KEY;

	private Key key;

	private final Long accessTokenValidationMs;

	private final Long refreshTokenValidationMs;

	private static final String ACCESS_TOKEN = "accessToken";
	private static final String REFRESH_TOKEN = "refreshToken";

	private static final long MILLIS_PER_SECOND = 1000L;

	public JwtTokenProvider(@Value("${spring.jwt.access-expiration}") Long accessTokenValidationMs, @Value("${spring.jwt.refresh-expiration}") Long refreshTokenValidationMs) {
		this.accessTokenValidationMs = accessTokenValidationMs;
		this.refreshTokenValidationMs = refreshTokenValidationMs;
	}

	@PostConstruct
	public void init() {
		byte[] decodedKey = Base64.getDecoder().decode(SECRET_KEY);
		this.key = Keys.hmacShaKeyFor(decodedKey);
	}

	public String createAccessToken(JwtClaimsSource source) {
		return createToken(source, accessTokenValidationMs);
	}

	public String createRefreshToken(JwtClaimsSource source) {
		return createToken(source, refreshTokenValidationMs);
	}

	public String createToken(JwtClaimsSource source, Long tokenValidTime) {
		Claims claims = Jwts.claims()
				.setSubject(source.getSubject());
		claims.put("email", source.getEmail());
		claims.put("provider", source.getProvider());
		claims.put("role", source.getUserRole());

		Instant now = Instant.now();

		return Jwts.builder()
			.setHeaderParam(Header.TYPE, Header.JWT_TYPE)
			.setClaims(claims)
			.setIssuedAt(Date.from(now))
			.setExpiration(Date.from(now.plusMillis(tokenValidTime)))
			.signWith(key, SignatureAlgorithm.HS512)
			.compact();
	}

	public Claims parseClaims(String token) {
		try {
			return Jwts.parserBuilder()
				.setSigningKey(key)
				.build()
				.parseClaimsJws(token)
				.getBody();
		} catch (ExpiredJwtException e) {
			throw ExpiredTokenException.EXCEPTION;
		} catch (JwtException e) {
			throw InvalidTokenException.EXCEPTION;
		}
	}

	public Claims extractAllClaims(String token) {
		return parseClaims(token);
	}

	public boolean validateToken(String token) {
		try {
			parseClaims(token);
			return true;
		} catch (ExpiredTokenException | InvalidTokenException e) {
			return false;
		}
	}

	public String resolveToken(HttpServletRequest request) {
		String bearerToken = request.getHeader("Authorization");
		if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
			return bearerToken.substring(7);
		}
		return null;
	}

	/**
	 *
	 * @param request
	 * @param tokenType : accessToken 또는 refreshToken
	 * @return
	 */
	public String resolveTokenFromCookie(HttpServletRequest request, String tokenType) {
		Cookie[] cookies = request.getCookies();
		if (cookies != null) {
			for (Cookie cookie : cookies) {
				if (tokenType.equals(cookie.getName())) {
					return cookie.getValue();
				}
			}
		}
		return null;
	}

	public String getEmail(String token) {
		return extractAllClaims(token).get("email", String.class);
	}

	public Long getUserId(String token) {
		return Long.valueOf(extractAllClaims(token).getSubject());
	}

	public ResponseCookie createCookie(String tokenType, JwtClaimsSource source) {
		String value = "";
		String path = "";
		long maxAgeSeconds;
		if (tokenType.equals(REFRESH_TOKEN)) {
			path = "/auth/reissue"; // RefreshToken은 reissue API에서만 전송되게 제한
			path = "/"; // 테스트 환경
			value = createRefreshToken(source);
			maxAgeSeconds = refreshTokenValidationMs / MILLIS_PER_SECOND;
		} else if (tokenType.equals(ACCESS_TOKEN)) {
			path = "/"; // 모든 경로에서 사용
			value = createAccessToken(source);
			maxAgeSeconds = accessTokenValidationMs / MILLIS_PER_SECOND;
		} else {
			throw InvalidTokenException.EXCEPTION;
		}

		return ResponseCookie.from(tokenType, value)
			.path(path)
			// .sameSite("None") // 프론트/백 분리 시 필수
			.sameSite("Lax") // 개발환경
			.httpOnly(true) // AccessToken 일 때도 JS 접근을 차단하는 것이 안전
			.secure(false) // HTTPS에서만 전송(로컬 테스트 시 false)
			// .domain("localhost") // 로컬 테스트 시 제거 권장
			.maxAge(maxAgeSeconds)
			.build();
	}

	/**
	 * 개별 쿠키 만료
	 * @return
	 */
	public ResponseCookie expireCookie(String tokenType) {
		String path="";

		if (tokenType.equals(REFRESH_TOKEN)) {
			path = "/auth/reissue";
			path = "/"; // 테스트 환경
		} else if (tokenType.equals(ACCESS_TOKEN)) {
			path = "/";
		} else {
			throw InvalidTokenException.EXCEPTION;
		}

		return ResponseCookie.from(tokenType, "")
			.path(path)
			// .sameSite("None") // 운영환경
			.sameSite("Lax") // 개발환경
			.httpOnly(true)
			.secure(false)
			.maxAge(0)
			.build();
	}

	/**
	 * AccessToken과 RefreshToken을 한 번에 만료
	 * @param response
	 */
	public void expireAll(HttpServletResponse response) {
		response.addHeader("Set-Cookie", expireCookie(ACCESS_TOKEN).toString());
		response.addHeader("Set-Cookie", expireCookie(REFRESH_TOKEN).toString());
	}

	/**
	 * JwtAuthenticationFilter에서 Authentication 객체 생성시 사용
	 * @param accessToken
	 * @return
	 */
	public UsernamePasswordAuthenticationToken getAuthentication(String accessToken) {
		Claims claims = extractAllClaims(accessToken);

		Long userId = getUserId(accessToken);

		UserRole role = UserRole.valueOf(
			claims.get("role").toString()
		);

		log.info("소셜로그인 역할 췍:{}", role.name());

		return new UsernamePasswordAuthenticationToken(
			userId,
			null,
			Arrays.asList(new SimpleGrantedAuthority("ROLE_" + role.name()))
		);
	}
}

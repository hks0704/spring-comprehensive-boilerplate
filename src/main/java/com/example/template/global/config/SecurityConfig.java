package com.example.template.global.config;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.example.template.domain.auth.handler.CustomAccessDeniedHandler;
import com.example.template.domain.auth.handler.CustomAuthenticationEntryPoint;
import com.example.template.domain.auth.oauth2.handler.OAuth2FailureHandler;
import com.example.template.domain.auth.oauth2.handler.OAuth2SuccessHandler;
import com.example.template.domain.auth.oauth2.service.CustomOAuth2UserService;
import com.example.template.domain.auth.service.TokenRedisService;
import com.example.template.global.jwt.JwtTokenProvider;
import com.example.template.global.jwt.filter.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
	private final CustomOAuth2UserService oAuth2UserService;
	private final JwtTokenProvider jwtTokenProvider;
	private final TokenRedisService tokenRedisService;
	private final CorsProperties corsProperties;
	private final OAuth2SuccessHandler oAuth2SuccessHandler;
	private final OAuth2FailureHandler oAuth2FailureHandler;

	@Bean
	public SecurityFilterChain configure(HttpSecurity httpSecurity) throws Exception{
		JwtAuthenticationFilter jwtAuthenticationFilter = new JwtAuthenticationFilter(jwtTokenProvider, tokenRedisService);

		httpSecurity
			.csrf(CsrfConfigurer::disable) // CSRF 비활성화
			.formLogin(AbstractHttpConfigurer::disable) // JWT 기반 인증 사용시 폼 로그인 비활성화
			.httpBasic(AbstractHttpConfigurer::disable) // HTTP Basic 인증 비활성화
			.headers(header -> header.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable)) // Clickjacking 방어를 위한 frameOptions 비활성화
			.cors(cors -> cors.configurationSource(corsConfigurationSource())) // CORS 설정

			// 세션 관리 비활성화
			.sessionManagement((sessionManagement) -> sessionManagement
				.sessionCreationPolicy(SessionCreationPolicy.STATELESS))


			// 인증 규칙 설정
			.authorizeHttpRequests((authorizationRequests) -> authorizationRequests
				// 회원가입, 로그인은 인증 없이 접근 가능
				.requestMatchers(
					"/api/v1/auth/signup",
					"/api/v1/auth/login",
					"/api/v1/auth/logout",
					"/api/v1/auth/reissue"
				).permitAll()

				// oauth
				.requestMatchers(
					"/oauth2/**",
					"/login/oauth2/**"
				).permitAll()

				// socket
				.requestMatchers(
					"/ws/**"
				).permitAll()

				// swagger
				.requestMatchers(
					"/swagger-ui/**",
					"/v3/api-docs/**",
					"/error"
				).permitAll()

				// .requestMatchers(HttpMethod.GET).permitAll() // GET 요청은 인증 없이 접근 가능 (테스트용)
				.anyRequest().authenticated())

			// OAuth2 로그인
			.oauth2Login(oauth2 -> oauth2
				.userInfoEndpoint(userInfo -> userInfo
					.userService(oAuth2UserService))
				.successHandler(oAuth2SuccessHandler)
				.failureHandler(oAuth2FailureHandler)
			)

			// 예외처리
			.exceptionHandling((exceptionHandling) -> exceptionHandling
				.authenticationEntryPoint(new CustomAuthenticationEntryPoint())  // 인증되지 않은 사용자가 접근할 경우
				.accessDeniedHandler(new CustomAccessDeniedHandler()))  // 인가되지 않은 사용자가 접근할 경우

			// JWT 인증 필터 추가
			.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
		return httpSecurity.build();
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOrigins(corsProperties.getAllowedOrigins());
		configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		configuration.setAllowedHeaders(Arrays.asList("*"));
		// configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With")); // Authorization 기반 인증

		configuration.setAllowCredentials(true);
		configuration.setMaxAge(3600L); // preflight 결과 캐시 시간(초)

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}

}

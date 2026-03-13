package com.example.template.global.config;

import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.example.template.global.config.resolver.UserArgumentResolver;

import lombok.RequiredArgsConstructor;

/**
 * 커스텀 resolver 설정 추가
 * - CORS 관련 설정은 SecurityConfig로 이동
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

	private final UserArgumentResolver userArgumentResolver;


	@Override
	public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
		resolvers.add(userArgumentResolver);
	}

}

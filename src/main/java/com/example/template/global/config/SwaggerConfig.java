package com.example.template.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class SwaggerConfig {

	@Bean
	public OpenAPI swagger() {
		Info info = new Info()
			.title("보일러플레이트 타이틀")
			.description("보일러 플레이트 템플릿 API")
			.version("0.0.1");
		// 헤더 쿠키 형태로 변경
		String securityScheme = "JWT TOKEN";
		SecurityRequirement securityRequirement = new SecurityRequirement().addList(securityScheme);
		Components components = new Components()
			.addSecuritySchemes(securityScheme, new SecurityScheme()
				.name(securityScheme)
				.type(SecurityScheme.Type.HTTP).scheme("Bearer").bearerFormat("JWT"));

		return new OpenAPI()
			.info(info)
			.addServersItem(new Server().url("/"))
			.addSecurityItem(securityRequirement)
			.components(components);
	}
}

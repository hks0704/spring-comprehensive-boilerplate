package com.example.template.global.enums;

import java.util.Arrays;

public enum Provider {
	LOCAL,
	KAKAO,
	GOOGLE,
	NAVER;

	public static Provider from(String registrationId) {
		return Arrays.stream(values())
			.filter(provider ->
				provider.name().equalsIgnoreCase(registrationId))
			.findFirst()
			.orElseThrow(() ->
				new IllegalArgumentException("Unsupported provider: " + registrationId)
			);
	}
}

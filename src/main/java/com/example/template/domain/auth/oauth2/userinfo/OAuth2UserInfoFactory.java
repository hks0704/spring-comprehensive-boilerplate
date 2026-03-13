package com.example.template.domain.auth.oauth2.userinfo;

import java.util.Map;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;

import com.example.template.global.enums.Provider;

public class OAuth2UserInfoFactory {
	public static OAuth2UserInfo getOAuth2UserInfo(Provider provider, Map<String, Object> attributes) {
		switch (provider) {
			case KAKAO -> {
				return new KakaoOAuth2UserInfo(attributes);
			}
			case GOOGLE -> {
				return new GoogleOAuth2UserInfo(attributes);
			}
			// case NAVER -> {
			// 	return new NaverOAuth2UserInfo(attributes);
			// }
		}
		throw new OAuth2AuthenticationException("INVALID PROVIDER TYPE");
	}
}

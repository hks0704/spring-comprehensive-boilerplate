package com.example.template.domain.auth.oauth2.userinfo;

import java.util.Map;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.template.domain.user.model.entity.User;
import com.example.template.domain.user.model.type.UserRole;
import com.example.template.domain.user.model.type.UserStatus;
import com.example.template.global.enums.Provider;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@ToString
@Builder(access = AccessLevel.PRIVATE)
@Getter
public class OAuth2Attribute {
	private Map<String, Object> attributes;
	private String nameAttributeKey;
	private String email;
	private String userName;
	private String picture;
	private Provider provider;

	public static OAuth2Attribute of(String registrationId, String attributeKey, Map<String, Object> attributes) {
		return switch (registrationId) {
			case "kakao" -> ofKakao("id", attributes);
			case "google" -> ofGoogle(attributeKey, attributes); // sub
			// case "naver" -> ofNaver("id", attributes);
			default -> throw new IllegalArgumentException(
				"Unsupported OAuth provider: " + registrationId
			);
		};
	}

	private static OAuth2Attribute ofKakao(String attributeKey, Map<String, Object> attributes) {
		Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
		Map<String, Object> kakaoProfile = (Map<String, Object>) kakaoAccount.get("profile");

		return OAuth2Attribute.builder()
			.nameAttributeKey(attributeKey)
			.userName(String.valueOf(kakaoProfile.get("nickname")))
			// .email(String.valueOf(kakaoAccount.get("email")))
			.email("dummydummy@kakao.com") // 변경된 카카오 정책상 임시 더미 이메일로 대체
			.picture(String.valueOf(kakaoProfile.get("profile_image_url")))
			.attributes(kakaoAccount)
			.provider(Provider.KAKAO)
			.build();
	}

	private static OAuth2Attribute ofGoogle(String attributeKey, Map<String, Object> attributes) {
		return OAuth2Attribute.builder()
			.userName(String.valueOf(attributes.get("name")))
			.email(String.valueOf(attributes.get("email")))
			.picture(String.valueOf(attributes.get("picture")))
			.attributes(attributes)
			.provider(Provider.GOOGLE)
			.build();
	}

	// private static OAuth2Attribute ofNaver(String attributeKey, Map<String, Object> attributes) {
	// 	Map<String, Object> response = (Map<String, Object>) attributes.get("response");
	//
	// 	return OAuth2Attribute.builder()
	// 		.email(String.valueOf(response.get("email")))
	// 		.attributes(response)
	// 		.provider(Provider.NAVER)
	// 		.build();
	// }

	public User toEntity(String encodedDummyPassword) {
		// 신규 가입 시 Attribute를 바탕으로 회원 엔티티 만들기

		System.out.println("이메일: ");
		System.out.println(this.getEmail());

		return User.builder()
			// .email(this.getEmail())
			.email(this.getEmail()==null?"dummy@kakao.com":this.getEmail()) // 카카오 정책상 변경
			.userName(this.getUserName())
			.provider(this.getProvider())
			.password(encodedDummyPassword)
			.status(UserStatus.PENDING)
			.role(UserRole.USER) // 기본 회원가입은 일반 회원으로 설정
			.build();
	}
}

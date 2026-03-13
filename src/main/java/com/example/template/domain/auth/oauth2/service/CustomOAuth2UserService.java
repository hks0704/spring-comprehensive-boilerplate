package com.example.template.domain.auth.oauth2.service;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.template.domain.auth.oauth2.principal.CustomOAuth2User;
import com.example.template.domain.auth.oauth2.userinfo.OAuth2Attribute;
import com.example.template.domain.auth.oauth2.userinfo.OAuth2UserInfo;
import com.example.template.domain.auth.oauth2.userinfo.OAuth2UserInfoFactory;
import com.example.template.domain.user.model.entity.User;
import com.example.template.domain.user.repository.UserRepository;
import com.example.template.global.enums.Provider;
import com.example.template.global.util.MaskingUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
		// 성공정보를 바탕으로 DefaultOAuth2UserService 객체를 만든 뒤 User를 받는다
		OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate = new DefaultOAuth2UserService();

		OAuth2User oAuth2User =delegate.loadUser(userRequest);

		// provider (google, kakao, naver ...)
		String registrationId = userRequest.getClientRegistration().getRegistrationId();

		Provider provider = Provider.from(registrationId);

		String nameAttributeKey = userRequest.getClientRegistration()
			.getProviderDetails().getUserInfoEndpoint().getUserNameAttributeName();

		// provider별 사용자 파싱
		OAuth2UserInfo userInfo = OAuth2UserInfoFactory.getOAuth2UserInfo(
				provider,
				oAuth2User.getAttributes());

		//provider 정보 기반 객체 생성
		OAuth2Attribute oAuth2Attribute = OAuth2Attribute.of(registrationId, nameAttributeKey, oAuth2User.getAttributes()); // 오류 부분

		// 기존 회원이면 update, 신규 회원이면 save
		User user = saveOrUpdate(oAuth2Attribute);

		// 권한 생성
		SimpleGrantedAuthority authority = new SimpleGrantedAuthority(user.getRole().getKey());

		return new CustomOAuth2User(
			Collections.singleton(authority),
			userInfo,
			nameAttributeKey
		);
	}

	public User saveOrUpdate(OAuth2Attribute oAuth2Attribute) {
		Optional<User> optionalUser = userRepository.findByEmailAndProvider(oAuth2Attribute.getEmail(), oAuth2Attribute.getProvider());

		if (optionalUser.isPresent()) {
			User user = optionalUser.get();
			log.info("기존 사용자 로그인: {}", MaskingUtil.maskEmail(user.getEmail()));
			return user;
		} else {
			// 소셜로그인의 경우 비밀번호를 임의의 사용불가 값으로 채운다
			String encodedDummyPassword = passwordEncoder.encode(UUID.randomUUID().toString());

			User newUser = oAuth2Attribute.toEntity(encodedDummyPassword);
			User savedUser = userRepository.save(newUser);
			log.info("신규 사용자 생성 완료: {}", savedUser.getEmail());
			return savedUser;
		}
	}

}

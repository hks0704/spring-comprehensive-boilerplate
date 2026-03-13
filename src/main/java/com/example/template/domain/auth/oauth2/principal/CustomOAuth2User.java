package com.example.template.domain.auth.oauth2.principal;

import java.util.Collection;
import java.util.Map;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;

import com.example.template.domain.auth.oauth2.claims.OAuthJwtClaims;
import com.example.template.domain.auth.oauth2.userinfo.OAuth2UserInfo;
import com.example.template.domain.user.model.type.UserRole;
import com.example.template.global.enums.Provider;
import com.example.template.global.jwt.claims.JwtClaimsSource;

import lombok.Getter;

@Getter
public class CustomOAuth2User extends DefaultOAuth2User {
	private final String email;
	private final Provider provider;
	private final String providerUserId;

	public CustomOAuth2User(Collection<? extends GrantedAuthority> authorities, Map<String, Object> attributes,
		String nameAttributeKey, String email, Provider provider, String providerUserId) {
		super(authorities, attributes, nameAttributeKey);
		this.email = email;
		this.provider = provider;
		this.providerUserId = providerUserId;
	}

	//protected Map<String, Object> attributes;
	//
	// 	public OAuth2UserInfo(Map<String, Object> attributes) {
	// 		this.attributes = attributes;
	// 	}
	//
	// 	public abstract String getId();
	//
	// 	public abstract String getUserName();
	//
	// 	public abstract String getEmail();
	public CustomOAuth2User(
		Collection<? extends GrantedAuthority> authorities,
		OAuth2UserInfo userInfo,
		String nameAttributeKey
	) {
		super(authorities, userInfo.getAttributes(), nameAttributeKey);

		this.email = userInfo.getEmail();
		this.provider = userInfo.getProvider();
		this.providerUserId = userInfo.getId();
	}

	public JwtClaimsSource toJwtClaimsSource() {
		return OAuthJwtClaims.builder()
			.email(email)
			.provider(provider)
			.providerUserId(providerUserId)
			.role(UserRole.USER) // 최초 OAuth는 USER 또는 GUEST
			.build();
	}
}

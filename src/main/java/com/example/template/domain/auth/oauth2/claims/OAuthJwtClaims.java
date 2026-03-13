package com.example.template.domain.auth.oauth2.claims;

import com.example.template.domain.user.model.type.UserRole;
import com.example.template.global.enums.Provider;
import com.example.template.global.jwt.claims.JwtClaimsSource;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OAuthJwtClaims implements JwtClaimsSource {
	private String email;
	private UserRole role;
	private Provider provider;
	private String providerUserId;

	@Override
	public String getSubject() {
		return provider.name() + "_" + providerUserId;
	}

	@Override
	public UserRole getUserRole() {
		return role;
	}
}

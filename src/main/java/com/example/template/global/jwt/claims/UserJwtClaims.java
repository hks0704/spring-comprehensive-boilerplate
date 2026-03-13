package com.example.template.global.jwt.claims;

import com.example.template.domain.user.model.entity.User;
import com.example.template.domain.user.model.type.UserRole;
import com.example.template.global.enums.Provider;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserJwtClaims implements JwtClaimsSource {

	private final String subject;
	private final String email;
	private final UserRole userRole;
	private final Provider provider;

	public static UserJwtClaims from(User user) {
		return new UserJwtClaims(
			String.valueOf(user.getId()),
			user.getEmail(),
			user.getRole(),
			user.getProvider()
		);
	}
}

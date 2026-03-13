package com.example.template.global.jwt.claims;

import com.example.template.domain.user.model.type.UserRole;
import com.example.template.global.enums.Provider;

public interface JwtClaimsSource {
	String getSubject();
	String getEmail();
	UserRole getUserRole();
	Provider getProvider();
}

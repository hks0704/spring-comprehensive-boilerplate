package com.example.template.domain.auth.oauth2.userinfo;

import java.util.Map;

import com.example.template.global.enums.Provider;

import lombok.Getter;

@Getter
public abstract class OAuth2UserInfo {
	protected Map<String, Object> attributes;

	public OAuth2UserInfo(Map<String, Object> attributes) {
		this.attributes = attributes;
	}

	public abstract String getId();

	public abstract String getUserName();

	public abstract String getEmail();

	public abstract Provider getProvider();

	public abstract String getProfileUrl();



}

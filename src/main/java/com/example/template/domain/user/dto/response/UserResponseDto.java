package com.example.template.domain.user.dto.response;

import java.time.LocalDateTime;

import com.example.template.domain.user.exception.UserNotFoundException;
import com.example.template.domain.user.model.entity.User;
import com.example.template.domain.user.model.type.UserRole;
import com.example.template.global.enums.Provider;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@Builder
public class UserResponseDto {

	private Long id;
	private String email;
	private String userName;
	private Provider provider;
	private UserRole role;

	public static UserResponseDto of(User user) {
		if (user == null) throw UserNotFoundException.EXCEPTION;

		return UserResponseDto.builder()
			.id(user.getId())
			.userName(user.getUserName())
			.email(user.getEmail())
			.provider(user.getProvider())
			.role(user.getRole())
			.build();
	}

}

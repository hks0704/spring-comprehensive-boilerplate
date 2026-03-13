package com.example.template.domain.user.service;

import com.example.template.domain.user.dto.request.UserDeleteRequestDto;
import com.example.template.domain.user.dto.request.UserNameUpdateRequestDto;
import com.example.template.domain.user.dto.request.UserPasswordUpdateRequestDto;
import com.example.template.domain.user.dto.response.UserResponseDto;

public interface UserService {

	UserResponseDto getUserInfo(Long id);

	void updateUserName(UserNameUpdateRequestDto dto, Long id);

	void updateUserPassword(UserPasswordUpdateRequestDto dto, Long id);

	void updateUserProfileImage(String profileImage, Long id);

	void deleteUser(UserDeleteRequestDto dto, Long id);
}

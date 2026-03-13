package com.example.template.domain.user.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.template.domain.user.dto.request.UserDeleteRequestDto;
import com.example.template.domain.user.dto.request.UserNameUpdateRequestDto;
import com.example.template.domain.user.dto.request.UserPasswordUpdateRequestDto;
import com.example.template.domain.user.dto.response.UserResponseDto;
import com.example.template.domain.user.service.UserService;
import com.example.template.global.config.resolver.UserId;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Validated // 추후 선택적으로 적용
@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/v1/user")
public class UserController {
	private final UserService userService;

	@Operation(summary = "회원 정보 조회")
	@GetMapping("/me")
	public ResponseEntity<UserResponseDto> getUserInfo(@UserId Long id) {
		log.debug("GET /api/v1/user/me userId={}", id);
		return ResponseEntity.ok().body(userService.getUserInfo(id));
	}

	@Operation(summary = "회원 이름 수정")
	@PutMapping("/name")
	public ResponseEntity<Void> updateUserName(@RequestBody @Valid UserNameUpdateRequestDto dto, @UserId Long id) {
		log.info("PUT /api/v1/user/name userId={}", id);
		userService.updateUserName(dto, id);
		return ResponseEntity.noContent().build();
	}

	@Operation(summary = "회원 비밀번호 수정")
	@PutMapping("/password")
	public ResponseEntity<Void> updateUserPassword(@RequestBody @Valid UserPasswordUpdateRequestDto dto, @UserId Long id) {
		log.info("PUT /api/v1/user/password userId={}", id);
		userService.updateUserPassword(dto, id);
		return ResponseEntity.noContent().build();
	}

	@Operation(summary = "회원 프로필 수정")
	@PutMapping("/profile-img")
	public ResponseEntity<Void> updateUserProfileImg(@RequestParam String profileImage, @UserId Long id) {
		log.info("PUT /api/v1/user/profile-img userId={}", id);
		userService.updateUserProfileImage(profileImage, id);
		return ResponseEntity.noContent().build();
	}

	@Operation(summary = "회원 탈퇴")
	@DeleteMapping
	public ResponseEntity<Void> deleteUser(@RequestBody @Valid UserDeleteRequestDto dto, @UserId Long id) {
		log.info("DELETE /api/v1/user userId={}", id);
		userService.deleteUser(dto, id);
		return ResponseEntity.noContent().build();
	}

}

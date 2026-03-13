package com.example.template.domain.user.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.template.domain.article.repository.ArticleRepository;
import com.example.template.domain.user.dto.request.UserDeleteRequestDto;
import com.example.template.domain.user.dto.request.UserNameUpdateRequestDto;
import com.example.template.domain.user.dto.request.UserPasswordUpdateRequestDto;
import com.example.template.domain.user.dto.response.UserResponseDto;
import com.example.template.domain.user.exception.DuplicatedUserNameException;
import com.example.template.domain.user.exception.PasswordMismatchException;
import com.example.template.domain.user.exception.UserNotFoundException;
import com.example.template.domain.user.model.entity.User;
import com.example.template.domain.user.repository.UserRepository;
import com.example.template.global.util.MaskingUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final ArticleRepository articleRepository;

	@Override
	@Transactional(readOnly = true)
	public UserResponseDto getUserInfo(Long id) {
		log.debug("Fetching user info userId={}", id);
		User user = userRepository.findById(id)
			.orElseThrow(() -> {
				log.warn("Fetching user info failed - user not found");
				return UserNotFoundException.EXCEPTION;
			});

		log.debug("Fetching user info success userId={}", user.getId());
		return UserResponseDto.of(user);
	}

	@Override
	@Transactional
	public void updateUserName(UserNameUpdateRequestDto dto, Long id) {
		log.info("Updating user name userId={}, newName={}", id, dto.getUserName());

		User user = userRepository.findById(id)
			.orElseThrow(() -> {
				log.warn("Updating user name failed - user not found");
				return UserNotFoundException.EXCEPTION;
			});

		if (userRepository.findByUserName(dto.getUserName()).isPresent()) {
			log.warn("Duplicated username attempt userId={}, name={}", id, dto.getUserName());
			throw DuplicatedUserNameException.EXCEPTION;
		}

		user.updateUserName(dto.getUserName());
		log.info("Updating user name success userId={}", user.getId());
	}

	@Override
	@Transactional
	public void updateUserPassword(UserPasswordUpdateRequestDto dto, Long id) {
		log.info("Updating user password userId={}", id);
		User user = userRepository.findById(id)
			.orElseThrow(() -> {
				log.warn("Updating user password failed - user not found");
				return UserNotFoundException.EXCEPTION;
			});

		if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
			log.warn("Password mismatch userId={}", id);
			throw PasswordMismatchException.EXCEPTION;
		}

		user.updatePassword(passwordEncoder.encode(dto.getPassword()));
		log.info("Updating user password success userId={}", user.getId());
	}

	@Override
	@Transactional
	public void updateUserProfileImage(String profileImage, Long id) {
		log.info("Updating user profile image userId={}", id);

		// TODO: 나중에 S3로 변경
		User user = userRepository.findById(id)
			.orElseThrow(() -> {
				log.warn("Updating user profile image failed - user not found");
				return UserNotFoundException.EXCEPTION;
			});

		user.updateProfileImage(profileImage);
		log.info("Updating user profile image success userId={}", user.getId());
	}

	@Override
	@Transactional
	public void deleteUser(UserDeleteRequestDto dto, Long id) {
		log.info("Deleting user userId={}", id);
		User user = userRepository.findById(id)
			.orElseThrow(() -> {
				log.warn("Deleting user failed - user not found");
				return UserNotFoundException.EXCEPTION;
			});

		if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
			log.warn("Delete user failed - password mismatch userId={}", id);
			throw PasswordMismatchException.EXCEPTION;
		}

		userRepository.delete(user);

		log.info("Deleting user success");
	}

}

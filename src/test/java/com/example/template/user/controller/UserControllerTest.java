package com.example.template.user.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import com.example.template.domain.user.repository.UserRepository;

@ExtendWith(SpringExtension.class)
@Transactional
@AutoConfigureMockMvc
@SpringBootTest
public class UserControllerTest {
	@Autowired
	private UserRepository userRepository;

	@Test
	@DisplayName("회원가입 성공")
	void 회원가입_성공() throws Exception {
		System.out.println("회원가입 비즈니스 로직을 추가");
	}
}

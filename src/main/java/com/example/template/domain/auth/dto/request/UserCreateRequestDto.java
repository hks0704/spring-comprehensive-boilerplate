package com.example.template.domain.auth.dto.request;

import com.example.template.domain.user.model.entity.User;
import com.example.template.domain.user.model.type.UserRole;
import com.example.template.domain.user.model.type.UserStatus;
import com.example.template.global.enums.Provider;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UserCreateRequestDto {

	@NotNull(message = "INVALID_USERNAME_LENGTH") // 이름을 입력해 주세요.
	@Size(min = 2, max = 10, message = "INVALID_USERNAME_LENGTH")
	private String userName;

	@NotNull(message = "이메일을 입력해 주세요.")
	@Email
	private String email;


	@NotNull(message = "비밀번호를 입력해 주세요.")
	@Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,20}$",
		message = "비밀번호는 8~20 자리이면서 1개 이상의 알파벳, 숫자, 특수문자를 포함해야합니다.")
	private String password;
	public User toEntity(String password) {
		return User.builder()
			.userName(userName)
			.email(email)
			.password(password)
			.role(UserRole.USER)
			.status(UserStatus.ACTIVE)
			.provider(Provider.LOCAL)
			.build();
	}
}

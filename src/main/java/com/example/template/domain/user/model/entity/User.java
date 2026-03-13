package com.example.template.domain.user.model.entity;

import static jakarta.persistence.CascadeType.*;
import static lombok.AccessLevel.*;

import java.util.ArrayList;
import java.util.List;

import com.example.template.global.enums.Provider;
import com.example.template.domain.article.model.entity.Article;
import com.example.template.global.jwt.claims.JwtClaimsSource;
import com.example.template.global.model.entity.BaseEntity;
import com.example.template.domain.user.model.type.UserRole;
import com.example.template.domain.user.model.type.UserStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = PROTECTED)
@AllArgsConstructor
@Builder
@Table(name = "user")
public class User extends BaseEntity implements JwtClaimsSource {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Size(min = 2, max = 50)
	@Column(nullable = false, length = 50)
	private String userName;


	@Size(min = 2, max = 100)
	@Column(nullable = false)
	private String password;

	@Size(min = 2, max = 50)
	@Column(nullable = false, unique = true, length = 50)
	private String email;

	@Enumerated(EnumType.STRING)
	private Provider provider;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private UserRole role; // USER, ADMIN, ...

	@Column
	private String profileImage;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private UserStatus status; // ACTIVE, INACTIVE, ...

	@OneToMany(mappedBy = "user", cascade = ALL, orphanRemoval = true)
	private List<Article> articles = new ArrayList<Article>();

	public void updateUserName(String userName) {
		this.userName = userName;
	}

	public void updatePassword(String password) {
		this.password = password;
	}

	public void updateProfileImage(String profileImage) {
		this.profileImage = profileImage;
	}

	public void deactivate() {
		this.status = UserStatus.INACTIVE;
	}

	@Override
	public String getSubject() {
		return String.valueOf(id);
	}

	@Override
	public UserRole getUserRole() {
		return role;
	}
}

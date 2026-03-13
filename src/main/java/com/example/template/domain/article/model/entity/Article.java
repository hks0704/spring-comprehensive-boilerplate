package com.example.template.domain.article.model.entity;

import static lombok.AccessLevel.*;

import com.example.template.domain.user.model.entity.User;
import com.example.template.global.model.entity.BaseEntity;
import com.example.template.domain.article.model.dto.request.ArticleUpdateRequestDto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = PROTECTED)
@AllArgsConstructor
@Table(name = "article")
public class Article extends BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 100)
	private String title;
	@Lob
	private String content;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	public Article update(ArticleUpdateRequestDto requestDto) {
		if (requestDto.getTitle() != null) this.title = requestDto.getTitle();
		if (requestDto.getContent() != null) this.title = requestDto.getContent();
		return this;
	}
}

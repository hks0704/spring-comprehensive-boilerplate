package com.example.template.global.model.entity;

import static lombok.AccessLevel.*;

import com.example.template.global.enums.FileCategory;
import com.example.template.global.enums.FileStatus;
import com.example.template.global.model.dto.request.S3FileRequestDto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = PROTECTED)
@AllArgsConstructor
@Table(name = "s3_file")
public class S3File extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;


	// S3내 파일 경로 및 이름 (예: "images/user/profile_123.png")
	@Column(nullable = false, unique = true, length = 255)
	private String objectKey;

	@Column(nullable = false, length = 500)
	private String url;

	@Column(nullable = false)
	private Long fileSize;

	@Column(nullable = false, length = 100)
	private String fileType;

	@Column(nullable = false, length = 255)
	private String fileName;

	@Column(nullable = false, length = 255)
	private String originalFileName;

	@Enumerated(EnumType.STRING)
	private FileCategory category;

	@Enumerated(EnumType.STRING)
	private FileStatus status;

	public S3File update(S3FileRequestDto requestDto) {
		if (requestDto.getUrl() != null) this.url = requestDto.getUrl();
		if (requestDto.getFileSize() != null) this.fileSize = requestDto.getFileSize();
		if (requestDto.getFileName() != null) this.fileName = requestDto.getFileName();
		if (requestDto.getFileType() != null) this.fileType = requestDto.getFileType();
		if (requestDto.getOriginalFileName() != null) this.originalFileName = requestDto.getOriginalFileName();
		return this;
	}

}

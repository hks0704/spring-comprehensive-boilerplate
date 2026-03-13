package com.example.template.global.model.dto.request;

import com.example.template.global.model.entity.S3File;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class S3FileRequestDto {

	private Long id;
	private String url;
	private Long fileSize;
	private String fileName;
	private String fileType;
	private String originalFileName;

	public S3File toEntity() {
		return S3File.builder()
			.id(this.id)
			.url(this.url)
			.fileName(this.fileName)
			.fileSize(this.fileSize)
			.fileType(this.fileType)
			.originalFileName(this.originalFileName)
			.build();

	}
}

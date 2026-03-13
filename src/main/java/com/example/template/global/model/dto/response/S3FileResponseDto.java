package com.example.template.global.model.dto.response;

import java.time.LocalDateTime;

import com.example.template.global.model.entity.S3File;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class S3FileResponseDto {

	private Long id;
	private String url;
	private Long fileSize;
	private String fileName;
	private String fileType;
	private String originalFileName;
	private LocalDateTime createdDate;
	private LocalDateTime updatedDate;

	public S3FileResponseDto(S3File entity) {
		this.id = entity.getId();
		this.url = entity.getUrl();
		this.fileName = entity.getFileName();
		this.fileSize = entity.getFileSize();
		this.fileType = entity.getFileType();
		this.createdDate = entity.getCreatedAt();
		this.updatedDate = entity.getUpdatedAt();
		this.originalFileName = entity.getOriginalFileName();
	}


}

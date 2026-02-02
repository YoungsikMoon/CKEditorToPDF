package com.moon0sik.ckeditor.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 게시글 생성 요청 DTO
 */
public record CreateArticleRequest(
        @NotBlank(message = "제목은 필수입니다") @Size(max = 500, message = "제목은 500자 이내여야 합니다") String title,

        @NotBlank(message = "내용은 필수입니다") String content,

        Long categoryId) {
}

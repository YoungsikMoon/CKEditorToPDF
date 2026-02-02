package com.moon0sik.ckeditor.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 인증 관련 DTO
 */
public class AuthDto {

    /**
     * 회사 가입 요청
     */
    public record CompanyRegisterRequest(
            @NotBlank(message = "회사명은 필수입니다") @Size(max = 100, message = "회사명은 100자 이하입니다") String companyName,

            @Size(max = 20, message = "사업자번호는 20자 이하입니다") String businessNumber,

            @NotBlank(message = "관리자 이메일은 필수입니다") @Email(message = "이메일 형식이 올바르지 않습니다") String adminEmail,

            @NotBlank(message = "관리자 비밀번호는 필수입니다") @Size(min = 8, max = 50, message = "비밀번호는 8~50자입니다") String adminPassword,

            @NotBlank(message = "관리자 이름은 필수입니다") @Size(max = 50, message = "이름은 50자 이하입니다") String adminName) {
    }

    /**
     * 회원 가입 요청
     */
    public record UserRegisterRequest(
            @NotBlank(message = "회사 코드는 필수입니다") String companyCode, // businessNumber로 회사 식별

            @NotBlank(message = "이메일은 필수입니다") @Email(message = "이메일 형식이 올바르지 않습니다") String email,

            @NotBlank(message = "비밀번호는 필수입니다") @Size(min = 8, max = 50, message = "비밀번호는 8~50자입니다") String password,

            @NotBlank(message = "이름은 필수입니다") @Size(max = 50, message = "이름은 50자 이하입니다") String name) {
    }

    /**
     * 로그인 요청
     */
    public record LoginRequest(
            @NotBlank(message = "이메일은 필수입니다") @Email(message = "이메일 형식이 올바르지 않습니다") String email,

            @NotBlank(message = "비밀번호는 필수입니다") String password) {
    }

    /**
     * 토큰 응답
     */
    public record TokenResponse(
            String accessToken,
            String tokenType,
            Long expiresIn,
            UserInfo user) {
        public static TokenResponse of(String accessToken, Long expiresIn, UserInfo user) {
            return new TokenResponse(accessToken, "Bearer", expiresIn, user);
        }
    }

    /**
     * 사용자 정보 (토큰 응답에 포함)
     */
    public record UserInfo(
            Long id,
            Long companySeq,
            String email,
            String name,
            String role) {
    }

    /**
     * 회사 가입 응답
     */
    public record CompanyRegisterResponse(
            Long companyId,
            String companyName,
            Long adminId,
            String adminEmail) {
    }

    /**
     * 회원 가입 응답
     */
    public record UserRegisterResponse(
            Long id,
            Long companySeq,
            String email,
            String name,
            String role) {
    }
}

package com.moon0sik.ckeditor.interfaces.rest;

import com.moon0sik.ckeditor.application.AuthApplicationService;
import com.moon0sik.ckeditor.application.dto.AuthDto.*;
import com.moon0sik.ckeditor.infrastructure.security.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 인증 API Controller
 * - 회사가입, 회원가입, 로그인, 토큰 갱신
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "인증 API")
public class AuthController {

    private final AuthApplicationService authService;

    @PostMapping("/company")
    @Operation(summary = "회사 가입", description = "회사 등록 및 Admin 계정 자동 생성")
    public ResponseEntity<CompanyRegisterResponse> registerCompany(
            @Valid @RequestBody CompanyRegisterRequest request) {
        CompanyRegisterResponse response = authService.registerCompany(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    @Operation(summary = "회원 가입", description = "기존 회사에 사용자 추가")
    public ResponseEntity<UserRegisterResponse> registerUser(
            @Valid @RequestBody UserRegisterRequest request) {
        UserRegisterResponse response = authService.registerUser(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    @Operation(summary = "로그인", description = "JWT 토큰 발급")
    public ResponseEntity<TokenResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse httpResponse) {
        TokenResponse response = authService.login(request);

        // Refresh Token은 HttpOnly Cookie로 설정
        // (실제 운영에서는 createRefreshToken 호출 필요)
        Cookie refreshCookie = new Cookie("refreshToken", "refresh_token_placeholder");
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(false); // 개발환경에서는 false
        refreshCookie.setPath("/api/auth");
        refreshCookie.setMaxAge(7 * 24 * 60 * 60); // 7일
        httpResponse.addCookie(refreshCookie);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    @Operation(summary = "토큰 갱신", description = "Refresh Token으로 새 Access Token 발급")
    public ResponseEntity<TokenResponse> refreshToken(
            @CookieValue(value = "refreshToken", required = false) String refreshToken) {
        if (refreshToken == null || refreshToken.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        TokenResponse response = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    @Operation(summary = "내 정보 조회", description = "현재 로그인한 사용자 정보")
    public ResponseEntity<UserInfo> getMyInfo(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.notFound().build();
        }
        UserInfo response = authService.getMyInfo(userDetails.getId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    @Operation(summary = "로그아웃", description = "Refresh Token 쿠키 삭제")
    public ResponseEntity<Void> logout(HttpServletResponse httpResponse) {
        Cookie refreshCookie = new Cookie("refreshToken", null);
        refreshCookie.setHttpOnly(true);
        refreshCookie.setPath("/api/auth");
        refreshCookie.setMaxAge(0); // 즉시 삭제
        httpResponse.addCookie(refreshCookie);

        return ResponseEntity.ok().build();
    }
}

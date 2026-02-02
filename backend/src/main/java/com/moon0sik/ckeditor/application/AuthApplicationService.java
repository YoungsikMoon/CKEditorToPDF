package com.moon0sik.ckeditor.application;

import com.moon0sik.ckeditor.application.dto.AuthDto.*;
import com.moon0sik.ckeditor.domain.company.Company;
import com.moon0sik.ckeditor.domain.company.CompanyRepository;
import com.moon0sik.ckeditor.domain.user.Role;
import com.moon0sik.ckeditor.domain.user.User;
import com.moon0sik.ckeditor.domain.user.UserRepository;
import com.moon0sik.ckeditor.global.exception.BusinessException;
import com.moon0sik.ckeditor.global.exception.ErrorCode;
import com.moon0sik.ckeditor.infrastructure.security.CustomUserDetails;
import com.moon0sik.ckeditor.infrastructure.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 인증 Application Service
 * - 회사가입, 회원가입, 로그인, 토큰 갱신 유스케이스
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AuthApplicationService {

        private final CompanyRepository companyRepository;
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtTokenProvider jwtTokenProvider;

        /**
         * 회사 가입 (Admin 계정 자동 생성)
         */
        @Transactional
        public CompanyRegisterResponse registerCompany(CompanyRegisterRequest request) {
                log.info("회사 가입 요청: {}", request.companyName());

                // 사업자번호 중복 체크
                if (request.businessNumber() != null &&
                                companyRepository.existsByBusinessNumber(request.businessNumber())) {
                        throw new BusinessException(ErrorCode.DUPLICATE_BUSINESS_NUMBER);
                }

                // 이메일 중복 체크
                if (userRepository.existsByEmail(request.adminEmail())) {
                        throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
                }

                // 회사 생성
                Company company = Company.create(request.companyName(), request.businessNumber());
                company = companyRepository.save(company);

                // Admin 사용자 생성
                String encodedPassword = passwordEncoder.encode(request.adminPassword());
                User admin = User.createAdmin(
                                company.getId(),
                                request.adminEmail(),
                                encodedPassword,
                                request.adminName());
                admin = userRepository.save(admin);

                log.info("회사 가입 완료: companyId={}, adminId={}", company.getId(), admin.getId());

                return new CompanyRegisterResponse(
                                company.getId(),
                                company.getName(),
                                admin.getId(),
                                admin.getEmail());
        }

        /**
         * 회원 가입 (기존 회사에 사용자 추가)
         */
        @Transactional
        public UserRegisterResponse registerUser(UserRegisterRequest request) {
                log.info("회원 가입 요청: {}", request.email());

                // 회사 확인 (사업자번호로 조회)
                Company company = companyRepository.findByBusinessNumber(request.companyCode())
                                .orElseThrow(() -> new BusinessException(ErrorCode.COMPANY_NOT_FOUND));

                // 이메일 중복 체크
                if (userRepository.existsByEmail(request.email())) {
                        throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
                }

                // 사용자 생성
                String encodedPassword = passwordEncoder.encode(request.password());
                User user = User.create(
                                company.getId(),
                                request.email(),
                                encodedPassword,
                                request.name(),
                                Role.USER // 기본 역할은 USER
                );
                user = userRepository.save(user);

                log.info("회원 가입 완료: userId={}, companySeq={}", user.getId(), user.getCompanySeq());

                return new UserRegisterResponse(
                                user.getId(),
                                user.getCompanySeq(),
                                user.getEmail(),
                                user.getName(),
                                user.getRole().name());
        }

        /**
         * 로그인
         */
        @Transactional
        public TokenResponse login(LoginRequest request) {
                log.info("로그인 시도: {}", request.email());

                // 사용자 조회
                User user = userRepository.findByEmail(request.email())
                                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

                // 계정 잠금 체크
                if (user.isLocked()) {
                        throw new BusinessException(ErrorCode.ACCOUNT_LOCKED);
                }

                // 비밀번호 검증
                if (!passwordEncoder.matches(request.password(), user.getPassword())) {
                        user.loginFail();
                        userRepository.save(user);
                        throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
                }

                // 로그인 성공 처리
                user.loginSuccess();
                userRepository.save(user);

                // 토큰 생성
                CustomUserDetails userDetails = CustomUserDetails.from(user);
                String accessToken = jwtTokenProvider.createAccessToken(userDetails);
                // Refresh Token은 AuthController에서 HttpOnly Cookie로 설정
                jwtTokenProvider.createRefreshToken(user.getEmail());

                log.info("로그인 성공: userId={}, companySeq={}", user.getId(), user.getCompanySeq());

                return TokenResponse.of(
                                accessToken,
                                jwtTokenProvider.getAccessTokenExpiration() / 1000, // 초 단위
                                new UserInfo(
                                                user.getId(),
                                                user.getCompanySeq(),
                                                user.getEmail(),
                                                user.getName(),
                                                user.getRole().name()));
        }

        /**
         * 토큰 갱신
         */
        public TokenResponse refreshToken(String refreshToken) {
                // Refresh Token 검증
                if (!jwtTokenProvider.validateToken(refreshToken)) {
                        throw new BusinessException(ErrorCode.INVALID_TOKEN);
                }

                String email = jwtTokenProvider.getEmail(refreshToken);
                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

                // 새 Access Token 발급
                CustomUserDetails userDetails = CustomUserDetails.from(user);
                String newAccessToken = jwtTokenProvider.createAccessToken(userDetails);

                return TokenResponse.of(
                                newAccessToken,
                                jwtTokenProvider.getAccessTokenExpiration() / 1000,
                                new UserInfo(
                                                user.getId(),
                                                user.getCompanySeq(),
                                                user.getEmail(),
                                                user.getName(),
                                                user.getRole().name()));
        }

        /**
         * 내 정보 조회
         */
        public UserInfo getMyInfo(Long userId) {
                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

                return new UserInfo(
                                user.getId(),
                                user.getCompanySeq(),
                                user.getEmail(),
                                user.getName(),
                                user.getRole().name());
        }
}

// Auth domain types - 백엔드 AuthDto와 1:1 매핑

/**
 * 로그인 요청
 */
export interface LoginRequest {
  email: string;
  password: string;
}

/**
 * 사용자 정보
 */
export interface UserInfo {
  id: number;
  companySeq: number;
  email: string;
  name: string;
  role: string;
}

/**
 * 토큰 응답
 */
export interface TokenResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  user: UserInfo;
}

/**
 * 회사 가입 요청
 */
export interface CompanyRegisterRequest {
  companyName: string;
  businessNumber?: string;
  adminEmail: string;
  adminPassword: string;
  adminName: string;
}

/**
 * 회사 가입 응답
 */
export interface CompanyRegisterResponse {
  companyId: number;
  companyName: string;
  adminId: number;
  adminEmail: string;
}

/**
 * 회원 가입 요청
 */
export interface UserRegisterRequest {
  companyCode: string;
  email: string;
  password: string;
  name: string;
}

/**
 * 회원 가입 응답
 */
export interface UserRegisterResponse {
  id: number;
  companySeq: number;
  email: string;
  name: string;
  role: string;
}

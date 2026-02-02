import { apiClient } from '@/shared/api';
import type {
  LoginRequest,
  TokenResponse,
  CompanyRegisterRequest,
  CompanyRegisterResponse,
  UserRegisterRequest,
  UserRegisterResponse,
  UserInfo,
} from '../model/types';

const AUTH_BASE = '/auth';

/**
 * 로그인
 */
export async function login(request: LoginRequest): Promise<TokenResponse> {
  const { data } = await apiClient.post<TokenResponse>(`${AUTH_BASE}/login`, request);
  return data;
}

/**
 * 로그아웃
 */
export async function logout(): Promise<void> {
  await apiClient.post(`${AUTH_BASE}/logout`);
}

/**
 * 토큰 갱신
 */
export async function refreshToken(): Promise<TokenResponse> {
  const { data } = await apiClient.post<TokenResponse>(`${AUTH_BASE}/refresh`);
  return data;
}

/**
 * 회사 가입 (Admin 계정 자동 생성)
 */
export async function registerCompany(
  request: CompanyRegisterRequest
): Promise<CompanyRegisterResponse> {
  const { data } = await apiClient.post<CompanyRegisterResponse>(
    `${AUTH_BASE}/company`,
    request
  );
  return data;
}

/**
 * 회원 가입 (기존 회사에 사용자 추가)
 */
export async function registerUser(
  request: UserRegisterRequest
): Promise<UserRegisterResponse> {
  const { data } = await apiClient.post<UserRegisterResponse>(
    `${AUTH_BASE}/register`,
    request
  );
  return data;
}

/**
 * 내 정보 조회
 */
export async function getMyInfo(): Promise<UserInfo> {
  const { data } = await apiClient.get<UserInfo>(`${AUTH_BASE}/me`);
  return data;
}

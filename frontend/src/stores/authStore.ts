import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import type { UserInfo, LoginRequest, TokenResponse } from '@/entities/auth/model/types';
import * as authApi from '@/entities/auth/api/authApi';

const TOKEN_KEY = 'ck_access_token';
const USER_KEY = 'ck_user_info';

export const useAuthStore = defineStore('auth', () => {
  // State - 안전한 초기화 함수
  const getSavedUser = (): UserInfo | null => {
    try {
      const saved = localStorage.getItem(USER_KEY);
      if (saved && saved !== 'undefined' && saved !== 'null') {
        return JSON.parse(saved);
      }
    } catch {
      localStorage.removeItem(USER_KEY); // 잘못된 데이터 정리
    }
    return null;
  };

  const accessToken = ref<string | null>(localStorage.getItem(TOKEN_KEY));
  const user = ref<UserInfo | null>(getSavedUser());

  // Getters
  const isAuthenticated = computed(() => !!accessToken.value && !!user.value);

  // Actions
  async function login(request: LoginRequest): Promise<TokenResponse> {
    const response = await authApi.login(request);
    setAuth(response);
    return response;
  }

  async function logout(): Promise<void> {
    try {
      await authApi.logout();
    } catch {
      // 서버 로그아웃 실패해도 로컬 상태 클리어
    }
    clearAuth();
  }

  async function checkAuth(): Promise<boolean> {
    if (!accessToken.value) {
      return false;
    }
    try {
      const userInfo = await authApi.getMyInfo();
      user.value = userInfo;
      localStorage.setItem(USER_KEY, JSON.stringify(userInfo));
      return true;
    } catch {
      clearAuth();
      return false;
    }
  }

  async function refreshToken(): Promise<boolean> {
    try {
      const response = await authApi.refreshToken();
      setAuth(response);
      return true;
    } catch {
      clearAuth();
      return false;
    }
  }

  function setAuth(response: TokenResponse): void {
    accessToken.value = response.accessToken;
    user.value = response.user;
    localStorage.setItem(TOKEN_KEY, response.accessToken);
    localStorage.setItem(USER_KEY, JSON.stringify(response.user));
  }

  function clearAuth(): void {
    accessToken.value = null;
    user.value = null;
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
  }

  function getAccessToken(): string | null {
    return accessToken.value;
  }

  return {
    // State
    accessToken,
    user,
    // Getters
    isAuthenticated,
    // Actions
    login,
    logout,
    checkAuth,
    refreshToken,
    getAccessToken,
    clearAuth,
  };
});

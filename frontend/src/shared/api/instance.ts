import axios, {
  type AxiosInstance,
  type InternalAxiosRequestConfig,
} from "axios";
import router from "@/app/router";

/**
 * 공유 Axios 인스턴스
 * - 모든 API 호출에서 재사용
 * - 인터셉터를 통한 JWT 토큰 및 멀티테넌시 헤더 주입
 * - 환경변수 VITE_API_BASE_URL로 API 서버 주소 설정 가능
 */
const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || "/api";

const apiClient: AxiosInstance = axios.create({
  baseURL: apiBaseUrl,
  timeout: 30000,
  headers: {
    "Content-Type": "application/json",
  },
});

// LocalStorage 키
const TOKEN_KEY = "ck_access_token";
const USER_KEY = "ck_user_info";

// 요청 인터셉터 - JWT 토큰 및 멀티테넌시 헤더 추가
apiClient.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // JWT 토큰 주입
    const token = localStorage.getItem(TOKEN_KEY);
    if (token) {
      config.headers["Authorization"] = `Bearer ${token}`;
    }

    // 멀티테넌시 헤더 주입 (사용자 정보에서 추출)
    const userJson = localStorage.getItem(USER_KEY);
    if (userJson) {
      try {
        const user = JSON.parse(userJson);
        if (user.companySeq) {
          config.headers["X-Company-Seq"] = String(user.companySeq);
        }
        if (user.id) {
          config.headers["X-User-Seq"] = String(user.id);
        }
      } catch {
        // JSON 파싱 오류 무시
      }
    } else {
      // 기본값 (포트폴리오용)
      config.headers["X-Company-Seq"] = "1";
      config.headers["X-User-Seq"] = "1";
    }

    return config;
  },
  (error) => Promise.reject(error),
);

// 응답 인터셉터 - 에러 처리 및 토큰 만료 시 리다이렉트
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const message =
      error.response?.data?.message || error.message || "Unknown error";
    console.error("[API Error]", message);

    // 401 Unauthorized - 토큰 만료 또는 인증 실패
    if (error.response?.status === 401) {
      // 로그인 페이지가 아닐 때만 리다이렉트
      if (router.currentRoute.value.name !== "login") {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
        router.push({ name: "login", query: { expired: "true" } });
      }
    }

    return Promise.reject(error);
  },
);

export { apiClient };
export default apiClient;

<script setup lang="ts">
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import * as authApi from '@/entities/auth/api/authApi';

const router = useRouter();

const form = reactive({
  companyCode: '',
  email: '',
  password: '',
  passwordConfirm: '',
  name: '',
});

const isLoading = ref(false);
const errorMessage = ref('');
const successMessage = ref('');

async function handleSubmit() {
  // 유효성 검사
  if (!form.companyCode || !form.email || !form.password || !form.name) {
    errorMessage.value = '필수 항목을 모두 입력해주세요.';
    return;
  }

  if (form.password !== form.passwordConfirm) {
    errorMessage.value = '비밀번호가 일치하지 않습니다.';
    return;
  }

  if (form.password.length < 8) {
    errorMessage.value = '비밀번호는 8자 이상이어야 합니다.';
    return;
  }

  isLoading.value = true;
  errorMessage.value = '';

  try {
    const response = await authApi.registerUser({
      companyCode: form.companyCode,
      email: form.email,
      password: form.password,
      name: form.name,
    });

    successMessage.value = `${response.name}님, 회원가입이 완료되었습니다. 로그인 페이지로 이동합니다.`;
    
    setTimeout(() => {
      router.push('/login');
    }, 2000);
  } catch (error: unknown) {
    const err = error as { response?: { data?: { message?: string } }; message?: string };
    errorMessage.value = err.response?.data?.message || err.message || '회원가입에 실패했습니다.';
  } finally {
    isLoading.value = false;
  }
}
</script>

<template>
  <div class="auth-container">
    <div class="auth-card">
      <h1 class="auth-title">회원가입</h1>
      <p class="auth-subtitle">기존 회사에 새 사용자로 가입합니다</p>

      <form @submit.prevent="handleSubmit" class="auth-form">
        <div class="form-group">
          <label for="companyCode">회사 코드 <span class="required">*</span></label>
          <input
            id="companyCode"
            v-model="form.companyCode"
            type="text"
            placeholder="회사에서 제공받은 사업자번호"
            :disabled="isLoading"
          />
          <span class="input-hint">회사 관리자에게 사업자번호를 확인하세요</span>
        </div>

        <div class="form-group">
          <label for="name">이름 <span class="required">*</span></label>
          <input
            id="name"
            v-model="form.name"
            type="text"
            placeholder="이름을 입력하세요"
            :disabled="isLoading"
          />
        </div>

        <div class="form-group">
          <label for="email">이메일 <span class="required">*</span></label>
          <input
            id="email"
            v-model="form.email"
            type="email"
            placeholder="example@company.com"
            :disabled="isLoading"
            autocomplete="email"
          />
        </div>

        <div class="form-group">
          <label for="password">비밀번호 <span class="required">*</span></label>
          <input
            id="password"
            v-model="form.password"
            type="password"
            placeholder="8자 이상 비밀번호"
            :disabled="isLoading"
            autocomplete="new-password"
          />
        </div>

        <div class="form-group">
          <label for="passwordConfirm">비밀번호 확인 <span class="required">*</span></label>
          <input
            id="passwordConfirm"
            v-model="form.passwordConfirm"
            type="password"
            placeholder="비밀번호를 다시 입력하세요"
            :disabled="isLoading"
            autocomplete="new-password"
          />
        </div>

        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>

        <div v-if="successMessage" class="success-message">
          {{ successMessage }}
        </div>

        <button type="submit" class="btn-primary" :disabled="isLoading || !!successMessage">
          <span v-if="isLoading">가입 중...</span>
          <span v-else>회원가입</span>
        </button>
      </form>

      <div class="auth-links">
        <p>
          이미 계정이 있으신가요?
          <RouterLink to="/login">로그인</RouterLink>
        </p>
        <p>
          회사를 새로 등록하시려면?
          <RouterLink to="/register/company">회사 가입</RouterLink>
        </p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.auth-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 200px);
  padding: 20px;
}

.auth-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.1);
  padding: 48px;
  width: 100%;
  max-width: 440px;
}

.auth-title {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  text-align: center;
  margin-bottom: 8px;
}

.auth-subtitle {
  font-size: 14px;
  color: #6b7280;
  text-align: center;
  margin-bottom: 32px;
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-group label {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.form-group label .required {
  color: #dc2626;
}

.form-group input {
  padding: 12px 16px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 15px;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.form-group input:focus {
  outline: none;
  border-color: #4f46e5;
  box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.1);
}

.form-group input:disabled {
  background: #f3f4f6;
  cursor: not-allowed;
}

.input-hint {
  font-size: 12px;
  color: #9ca3af;
}

.error-message {
  background: #fef2f2;
  color: #dc2626;
  padding: 12px 16px;
  border-radius: 8px;
  font-size: 14px;
  border: 1px solid #fecaca;
}

.success-message {
  background: #f0fdf4;
  color: #16a34a;
  padding: 12px 16px;
  border-radius: 8px;
  font-size: 14px;
  border: 1px solid #bbf7d0;
}

.btn-primary {
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  color: white;
  border: none;
  padding: 14px 24px;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.4);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.auth-links {
  margin-top: 24px;
  text-align: center;
}

.auth-links p {
  font-size: 14px;
  color: #6b7280;
  margin: 8px 0;
}

.auth-links a {
  color: #4f46e5;
  font-weight: 500;
  text-decoration: none;
}

.auth-links a:hover {
  text-decoration: underline;
}
</style>

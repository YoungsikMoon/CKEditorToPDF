<script setup lang="ts">
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import * as authApi from '@/entities/auth/api/authApi';

const router = useRouter();

const form = reactive({
  companyName: '',
  businessNumber: '',
  adminEmail: '',
  adminPassword: '',
  adminPasswordConfirm: '',
  adminName: '',
});

const isLoading = ref(false);
const errorMessage = ref('');
const successMessage = ref('');

async function handleSubmit() {
  // 유효성 검사
  if (!form.companyName || !form.adminEmail || !form.adminPassword || !form.adminName) {
    errorMessage.value = '필수 항목을 모두 입력해주세요.';
    return;
  }

  if (form.adminPassword !== form.adminPasswordConfirm) {
    errorMessage.value = '비밀번호가 일치하지 않습니다.';
    return;
  }

  if (form.adminPassword.length < 8) {
    errorMessage.value = '비밀번호는 8자 이상이어야 합니다.';
    return;
  }

  isLoading.value = true;
  errorMessage.value = '';

  try {
    const response = await authApi.registerCompany({
      companyName: form.companyName,
      businessNumber: form.businessNumber || undefined,
      adminEmail: form.adminEmail,
      adminPassword: form.adminPassword,
      adminName: form.adminName,
    });

    successMessage.value = `회사 "${response.companyName}"이(가) 등록되었습니다. 로그인 페이지로 이동합니다.`;
    
    setTimeout(() => {
      router.push('/login');
    }, 2000);
  } catch (error: unknown) {
    const err = error as { response?: { data?: { message?: string } }; message?: string };
    errorMessage.value = err.response?.data?.message || err.message || '회사 가입에 실패했습니다.';
  } finally {
    isLoading.value = false;
  }
}
</script>

<template>
  <div class="auth-container">
    <div class="auth-card">
      <h1 class="auth-title">회사 가입</h1>
      <p class="auth-subtitle">새 회사를 등록하고 관리자 계정을 생성합니다</p>

      <form @submit.prevent="handleSubmit" class="auth-form">
        <div class="form-section">
          <h3 class="section-title">회사 정보</h3>
          
          <div class="form-group">
            <label for="companyName">회사명 <span class="required">*</span></label>
            <input
              id="companyName"
              v-model="form.companyName"
              type="text"
              placeholder="회사명을 입력하세요"
              :disabled="isLoading"
            />
          </div>

          <div class="form-group">
            <label for="businessNumber">사업자번호</label>
            <input
              id="businessNumber"
              v-model="form.businessNumber"
              type="text"
              placeholder="000-00-00000 (선택)"
              :disabled="isLoading"
            />
          </div>
        </div>

        <div class="form-section">
          <h3 class="section-title">관리자 정보</h3>
          
          <div class="form-group">
            <label for="adminName">관리자 이름 <span class="required">*</span></label>
            <input
              id="adminName"
              v-model="form.adminName"
              type="text"
              placeholder="이름을 입력하세요"
              :disabled="isLoading"
            />
          </div>

          <div class="form-group">
            <label for="adminEmail">관리자 이메일 <span class="required">*</span></label>
            <input
              id="adminEmail"
              v-model="form.adminEmail"
              type="email"
              placeholder="admin@company.com"
              :disabled="isLoading"
              autocomplete="email"
            />
          </div>

          <div class="form-group">
            <label for="adminPassword">비밀번호 <span class="required">*</span></label>
            <input
              id="adminPassword"
              v-model="form.adminPassword"
              type="password"
              placeholder="8자 이상 비밀번호"
              :disabled="isLoading"
              autocomplete="new-password"
            />
          </div>

          <div class="form-group">
            <label for="adminPasswordConfirm">비밀번호 확인 <span class="required">*</span></label>
            <input
              id="adminPasswordConfirm"
              v-model="form.adminPasswordConfirm"
              type="password"
              placeholder="비밀번호를 다시 입력하세요"
              :disabled="isLoading"
              autocomplete="new-password"
            />
          </div>
        </div>

        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>

        <div v-if="successMessage" class="success-message">
          {{ successMessage }}
        </div>

        <button type="submit" class="btn-primary" :disabled="isLoading || !!successMessage">
          <span v-if="isLoading">가입 중...</span>
          <span v-else>회사 가입</span>
        </button>
      </form>

      <div class="auth-links">
        <p>
          이미 계정이 있으신가요?
          <RouterLink to="/login">로그인</RouterLink>
        </p>
        <p>
          기존 회사에 가입하시려면?
          <RouterLink to="/register">회원가입</RouterLink>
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
  max-width: 520px;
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
  gap: 24px;
}

.form-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #374151;
  padding-bottom: 8px;
  border-bottom: 1px solid #e5e7eb;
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

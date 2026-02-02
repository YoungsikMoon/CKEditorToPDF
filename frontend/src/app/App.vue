<script setup lang="ts">
import { RouterView, RouterLink } from 'vue-router';
import { useAuthStore } from '@/stores/authStore';
import { useRouter } from 'vue-router';

const authStore = useAuthStore();
const router = useRouter();

async function handleLogout() {
  await authStore.logout();
  router.push('/login');
}
</script>

<template>
  <div id="app-container">
    <header class="app-header">
      <div class="container">
        <RouterLink to="/" class="logo">CKEditor PDF</RouterLink>
        <nav>
          <template v-if="authStore.isAuthenticated">
            <RouterLink to="/articles">게시글</RouterLink>
            <RouterLink to="/articles/new">새 글</RouterLink>
          </template>
        </nav>
        <div class="auth-nav">
          <template v-if="authStore.isAuthenticated">
            <span class="user-info">{{ authStore.user?.name }}님</span>
            <button @click="handleLogout" class="btn-logout">로그아웃</button>
          </template>
          <template v-else>
            <RouterLink to="/login" class="btn-login">로그인</RouterLink>
            <RouterLink to="/register/company" class="btn-register">회사 가입</RouterLink>
          </template>
        </div>
      </div>
    </header>
    
    <main class="app-main">
      <RouterView />
    </main>
    
    <footer class="app-footer">
      <div class="container">
        <p>© 2026 CKEditor PDF Export</p>
      </div>
    </footer>
  </div>
</template>

<style>
@import url('https://fonts.googleapis.com/css2?family=Noto+Sans+KR:wght@400;500;700&display=swap');

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Noto Sans KR', sans-serif;
  background: #f3f4f6;
  color: #1f2937;
}

#app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.app-header {
  background: white;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  padding: 16px 0;
}

.app-header .container {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo {
  font-size: 20px;
  font-weight: 700;
  color: #4f46e5;
  text-decoration: none;
}

nav {
  display: flex;
  gap: 24px;
}

nav a {
  color: #6b7280;
  text-decoration: none;
  font-weight: 500;
}

nav a:hover,
nav a.router-link-active {
  color: #4f46e5;
}

.auth-nav {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  font-size: 14px;
  color: #374151;
  font-weight: 500;
}

.btn-logout {
  background: transparent;
  border: 1px solid #d1d5db;
  color: #6b7280;
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-logout:hover {
  background: #f3f4f6;
  border-color: #9ca3af;
  color: #374151;
}

.btn-login {
  color: #4f46e5;
  text-decoration: none;
  font-weight: 500;
  padding: 8px 16px;
}

.btn-login:hover {
  text-decoration: underline;
}

.btn-register {
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  color: white;
  text-decoration: none;
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  transition: transform 0.2s, box-shadow 0.2s;
}

.btn-register:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.4);
}

.app-main {
  flex: 1;
  padding: 24px 0;
}

.app-footer {
  background: #1f2937;
  color: #9ca3af;
  padding: 20px 0;
  text-align: center;
  font-size: 14px;
}
</style>

<script setup lang="ts">
import { ref } from 'vue';
import axios from 'axios';

interface Props {
  htmlContent: string;
  title?: string;
}

const props = withDefaults(defineProps<Props>(), {
  title: '미리보기',
});

const loading = ref(false);
const error = ref('');
const showPreview = ref(false);
const pdfUrl = ref('');

const API_BASE = import.meta.env.VITE_API_BASE_URL || '/api';

const openPreview = async () => {
  if (!props.htmlContent.trim()) {
    error.value = '내용을 입력하세요.';
    return;
  }

  loading.value = true;
  error.value = '';
  
  try {
    // 직접 HTML에서 PDF 생성 (저장 안 된 상태)
    const response = await axios.post(
      `${API_BASE}/articles/preview-pdf`,
      {
        htmlContent: props.htmlContent,
        title: props.title,
      },
      { responseType: 'blob' }
    );
    
    // Blob으로 PDF URL 생성
    const blob = new Blob([response.data], { type: 'application/pdf' });
    pdfUrl.value = window.URL.createObjectURL(blob);
    showPreview.value = true;
  } catch (e) {
    error.value = 'PDF 생성에 실패했습니다.';
    console.error(e);
  } finally {
    loading.value = false;
  }
};

const closePreview = () => {
  showPreview.value = false;
  if (pdfUrl.value) {
    window.URL.revokeObjectURL(pdfUrl.value);
    pdfUrl.value = '';
  }
};

const downloadFromPreview = () => {
  const link = document.createElement('a');
  link.href = pdfUrl.value;
  link.download = `${props.title || '문서'}.pdf`;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
};

defineExpose({ openPreview, loading, error });
</script>

<template>
  <button
    class="pdf-live-preview-btn"
    :disabled="loading"
    @click="openPreview"
    type="button"
  >
    <svg
      v-if="!loading"
      class="icon"
      width="16"
      height="16"
      fill="currentColor"
      viewBox="0 0 16 16"
    >
      <path d="M10.5 8a2.5 2.5 0 1 1-5 0 2.5 2.5 0 0 1 5 0z"/>
      <path d="M0 8s3-5.5 8-5.5S16 8 16 8s-3 5.5-8 5.5S0 8 0 8zm8 3.5a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7z"/>
    </svg>
    <svg
      v-else
      class="icon animate-spin"
      width="16"
      height="16"
      fill="none"
      viewBox="0 0 24 24"
    >
      <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
      <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"/>
    </svg>
    <span>{{ loading ? 'PDF 생성 중...' : 'PDF 미리보기' }}</span>
  </button>

  <!-- 에러 메시지 -->
  <div v-if="error" class="text-destructive text-sm mt-2">{{ error }}</div>

  <!-- 미리보기 모달 -->
  <Teleport to="body">
    <div v-if="showPreview" class="pdf-modal-overlay" @click.self="closePreview">
      <div class="pdf-modal">
        <!-- 헤더 -->
        <div class="pdf-modal-header">
          <h3>{{ props.title }} - PDF 미리보기</h3>
          <div class="pdf-modal-actions">
            <button class="download-btn" @click="downloadFromPreview" type="button">
              <svg width="16" height="16" fill="currentColor" viewBox="0 0 16 16">
                <path d="M.5 9.9a.5.5 0 0 1 .5.5v2.5a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-2.5a.5.5 0 0 1 1 0v2.5a2 2 0 0 1-2 2H2a2 2 0 0 1-2-2v-2.5a.5.5 0 0 1 .5-.5z"/>
                <path d="M7.646 11.854a.5.5 0 0 0 .708 0l3-3a.5.5 0 0 0-.708-.708L8.5 10.293V1.5a.5.5 0 0 0-1 0v8.793L5.354 8.146a.5.5 0 1 0-.708.708l3 3z"/>
              </svg>
              다운로드
            </button>
            <button class="close-btn" @click="closePreview" type="button">
              <svg width="20" height="20" fill="currentColor" viewBox="0 0 16 16">
                <path d="M2.146 2.854a.5.5 0 1 1 .708-.708L8 7.293l5.146-5.147a.5.5 0 0 1 .708.708L8.707 8l5.147 5.146a.5.5 0 0 1-.708.708L8 8.707l-5.146 5.147a.5.5 0 0 1-.708-.708L7.293 8 2.146 2.854z"/>
              </svg>
            </button>
          </div>
        </div>
        
        <!-- PDF 뷰어 -->
        <div class="pdf-modal-body">
          <iframe
            :src="pdfUrl"
            class="pdf-iframe"
            frameborder="0"
          />
        </div>
      </div>
    </div>
  </Teleport>
</template>

<style scoped>
.pdf-live-preview-btn {
  @apply inline-flex items-center gap-2 px-4 py-2 text-sm font-medium rounded-lg transition-all;
  @apply bg-gradient-to-r from-purple-500 to-purple-600 text-white;
  @apply hover:from-purple-600 hover:to-purple-700;
  @apply disabled:opacity-70 disabled:cursor-not-allowed;
  @apply shadow-md hover:shadow-lg;
}

.icon {
  @apply w-4 h-4;
}

.animate-spin {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 모달 오버레이 */
.pdf-modal-overlay {
  @apply fixed inset-0 z-50 flex items-center justify-center;
  background: rgba(0, 0, 0, 0.8);
  backdrop-filter: blur(4px);
}

/* 모달 컨테이너 */
.pdf-modal {
  @apply bg-background rounded-xl shadow-2xl flex flex-col;
  width: 90vw;
  height: 90vh;
  max-width: 1200px;
}

/* 모달 헤더 */
.pdf-modal-header {
  @apply flex items-center justify-between px-6 py-4 border-b border-border;
}

.pdf-modal-header h3 {
  @apply text-lg font-semibold truncate;
}

.pdf-modal-actions {
  @apply flex items-center gap-3;
}

.download-btn {
  @apply inline-flex items-center gap-2 px-4 py-2 text-sm font-medium rounded-lg;
  @apply bg-gradient-to-r from-green-500 to-green-600 text-white;
  @apply hover:from-green-600 hover:to-green-700;
  @apply transition-all shadow-md hover:shadow-lg;
}

.close-btn {
  @apply p-2 rounded-lg text-muted-foreground;
  @apply hover:bg-muted hover:text-foreground;
  @apply transition-all;
}

/* 모달 바디 */
.pdf-modal-body {
  @apply flex-1 overflow-hidden;
}

.pdf-iframe {
  @apply w-full h-full;
}
</style>

<script setup lang="ts">
import { ref } from 'vue';
import { articleApi, type Article } from '@/entities/article';

interface Props {
  article: Article;
}

const props = defineProps<Props>();

const loading = ref(false);
const error = ref('');

const downloadPdf = async () => {
  loading.value = true;
  error.value = '';
  
  try {
    const response = await articleApi.downloadPdf(props.article.id);
    
    // Blob 생성 및 다운로드
    const blob = new Blob([response.data], { type: 'application/pdf' });
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `${props.article.title}.pdf`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    window.URL.revokeObjectURL(url);
  } catch (e) {
    error.value = 'PDF 생성에 실패했습니다.';
  } finally {
    loading.value = false;
  }
};

defineExpose({ downloadPdf, loading, error });
</script>

<template>
  <button
    class="pdf-download-btn"
    :disabled="loading"
    @click="downloadPdf"
  >
    <svg
      v-if="!loading"
      class="icon"
      width="16"
      height="16"
      fill="currentColor"
      viewBox="0 0 16 16"
    >
      <path d="M.5 9.9a.5.5 0 0 1 .5.5v2.5a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-2.5a.5.5 0 0 1 1 0v2.5a2 2 0 0 1-2 2H2a2 2 0 0 1-2-2v-2.5a.5.5 0 0 1 .5-.5z"/>
      <path d="M7.646 11.854a.5.5 0 0 0 .708 0l3-3a.5.5 0 0 0-.708-.708L8.5 10.293V1.5a.5.5 0 0 0-1 0v8.793L5.354 8.146a.5.5 0 1 0-.708.708l3 3z"/>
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
    <span>{{ loading ? 'PDF 생성 중...' : 'PDF 다운로드' }}</span>
  </button>
</template>

<style scoped>
.pdf-download-btn {
  @apply inline-flex items-center gap-2 px-4 py-2 text-sm font-medium rounded-lg transition-all;
  @apply bg-gradient-to-r from-red-500 to-red-600 text-white;
  @apply hover:from-red-600 hover:to-red-700;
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
</style>

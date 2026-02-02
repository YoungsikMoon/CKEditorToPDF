import { ref } from 'vue';
import { articleApi, type Article } from '@/entities/article';

/**
 * PDF Export Composable
 * - PDF 다운로드 로직을 캡슐화
 */
export function usePdfExport() {
  const loading = ref(false);
  const error = ref('');

  const downloadPdf = async (article: Article) => {
    loading.value = true;
    error.value = '';
    
    try {
      const response = await articleApi.downloadPdf(article.id);
      
      const blob = new Blob([response.data], { type: 'application/pdf' });
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `${article.title}.pdf`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);
      
      return true;
    } catch (e) {
      error.value = 'PDF 생성에 실패했습니다.';
      return false;
    } finally {
      loading.value = false;
    }
  };

  const checkPdfStatus = async () => {
    try {
      const response = await articleApi.getPdfStatus();
      return response.data.available;
    } catch {
      return false;
    }
  };

  return {
    loading,
    error,
    downloadPdf,
    checkPdfStatus,
  };
}

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { articleApi, type Article } from '@/entities/article';
import { Button } from '@/shared/ui';
import { Card, CardHeader, CardTitle, CardContent } from '@/shared/ui';

const router = useRouter();
const articles = ref<Article[]>([]);
const loading = ref(false);
const error = ref('');

const fetchArticles = async () => {
  loading.value = true;
  error.value = '';
  try {
    const response = await articleApi.getArticles();
    articles.value = response.data;
  } catch (e: unknown) {
    const err = e as { response?: { data?: { message?: string } } };
    error.value = err.response?.data?.message || '게시글을 불러오는 데 실패했습니다.';
  } finally {
    loading.value = false;
  }
};

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleDateString('ko-KR');
};

const goToCreate = () => {
  router.push('/articles/new');
};

const goToView = (id: number) => {
  router.push(`/articles/${id}`);
};

onMounted(fetchArticles);
</script>

<template>
  <div class="max-w-6xl mx-auto p-5">
    <!-- Header -->
    <Card class="mb-6">
      <CardHeader class="flex-row justify-between items-center">
        <CardTitle class="text-2xl">게시글 목록</CardTitle>
        <Button @click="goToCreate">
          <svg width="16" height="16" fill="currentColor" viewBox="0 0 16 16" class="mr-1">
            <path d="M8 2a.5.5 0 0 1 .5.5v5h5a.5.5 0 0 1 0 1h-5v5a.5.5 0 0 1-1 0v-5h-5a.5.5 0 0 1 0-1h5v-5A.5.5 0 0 1 8 2Z"/>
          </svg>
          새 게시글
        </Button>
      </CardHeader>
    </Card>

    <!-- Loading -->
    <div v-if="loading" class="flex items-center justify-center py-16 text-muted-foreground">
      <div class="w-6 h-6 border-2 border-border border-t-primary rounded-full animate-spin mr-3" />
      로딩 중...
    </div>

    <!-- Error -->
    <div v-else-if="error" class="text-center py-10 text-destructive bg-destructive/10 rounded-xl">
      {{ error }}
    </div>

    <!-- Empty -->
    <div v-else-if="articles.length === 0" class="text-center py-16 text-muted-foreground">
      게시글이 없습니다.
    </div>

    <!-- Table -->
    <Card v-else>
      <CardContent class="p-0">
        <table class="w-full">
          <thead>
            <tr class="border-b border-border bg-muted/50">
              <th class="p-4 text-left font-medium text-muted-foreground w-16">번호</th>
              <th class="p-4 text-left font-medium text-muted-foreground">제목</th>
              <th class="p-4 text-left font-medium text-muted-foreground w-20">상태</th>
              <th class="p-4 text-left font-medium text-muted-foreground w-20">조회수</th>
              <th class="p-4 text-left font-medium text-muted-foreground w-28">작성일</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="article in articles"
              :key="article.id"
              class="border-b border-border last:border-0 hover:bg-muted/30 cursor-pointer transition-colors"
              @click="goToView(article.id)"
            >
              <td class="p-4 text-muted-foreground">{{ article.id }}</td>
              <td class="p-4 font-medium">
                <span v-if="article.isPinned" class="mr-1">📌</span>
                {{ article.title }}
              </td>
              <td class="p-4">
                <span 
                  class="px-2 py-1 rounded text-xs font-medium"
                  :class="{
                    'bg-yellow-100 text-yellow-800': article.status === 'DRAFT',
                    'bg-green-100 text-green-800': article.status === 'PUBLISHED',
                    'bg-gray-100 text-gray-600': article.status === 'ARCHIVED',
                  }"
                >
                  {{ article.status === 'DRAFT' ? '임시' : article.status === 'PUBLISHED' ? '발행' : '보관' }}
                </span>
              </td>
              <td class="p-4 text-muted-foreground">{{ article.viewCount }}</td>
              <td class="p-4 text-muted-foreground">{{ formatDate(article.regDt) }}</td>
            </tr>
          </tbody>
        </table>
      </CardContent>
    </Card>
  </div>
</template>

<style scoped>
.animate-spin {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { articleApi, type Article } from '@/entities/article';
import { PdfDownloadButton, PdfPreviewButton } from '@/features/pdf-export';
import { Button } from '@/shared/ui';
import { Card, CardHeader, CardTitle, CardContent } from '@/shared/ui';

const router = useRouter();
const route = useRoute();

const articleId = Number(route.params.id);
const article = ref<Article | null>(null);
const loading = ref(false);
const error = ref('');

const fetchArticle = async () => {
  loading.value = true;
  try {
    const response = await articleApi.getArticle(articleId);
    article.value = response.data;
  } catch (e: unknown) {
    error.value = '게시글을 불러오는 데 실패했습니다.';
  } finally {
    loading.value = false;
  }
};

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleString('ko-KR');
};

const goToEdit = () => {
  router.push(`/articles/${articleId}/edit`);
};

const goToList = () => {
  router.push('/articles');
};

const handleDelete = async () => {
  if (!confirm('정말 삭제하시겠습니까?')) return;

  try {
    await articleApi.deleteArticle(articleId);
    router.push('/articles');
  } catch {
    error.value = '삭제에 실패했습니다.';
  }
};

const handlePublish = async () => {
  try {
    await articleApi.publishArticle(articleId);
    await fetchArticle();
  } catch {
    error.value = '발행에 실패했습니다.';
  }
};

onMounted(fetchArticle);
</script>

<template>
  <div class="max-w-4xl mx-auto p-5">
    <!-- Loading -->
    <div v-if="loading" class="flex flex-col items-center justify-center py-16 text-muted-foreground gap-4">
      <div class="w-10 h-10 border-3 border-border border-t-primary rounded-full animate-spin" />
      <span>로딩 중...</span>
    </div>

    <!-- Error -->
    <div v-else-if="error" class="text-center py-10 text-destructive bg-destructive/10 rounded-xl">
      {{ error }}
    </div>

    <!-- Content -->
    <template v-else-if="article">
      <!-- Header -->
      <div class="flex justify-between items-center mb-5">
        <Button variant="outline" @click="goToList">
          <svg width="16" height="16" fill="currentColor" viewBox="0 0 16 16">
            <path fill-rule="evenodd" d="M15 8a.5.5 0 0 0-.5-.5H2.707l3.147-3.146a.5.5 0 1 0-.708-.708l-4 4a.5.5 0 0 0 0 .708l4 4a.5.5 0 0 0 .708-.708L2.707 8.5H14.5A.5.5 0 0 0 15 8z"/>
          </svg>
          목록으로
        </Button>
        
        <div class="flex gap-2">
          <PdfPreviewButton :article="article" />
          <PdfDownloadButton :article="article" />
          <Button 
            v-if="article.status === 'DRAFT'" 
            variant="default"
            class="bg-green-500 hover:bg-green-600"
            @click="handlePublish"
          >
            발행
          </Button>
          <Button variant="default" @click="goToEdit">수정</Button>
          <Button variant="destructive" @click="handleDelete">삭제</Button>
        </div>
      </div>

      <!-- Article Card -->
      <Card>
        <CardHeader>
          <CardTitle class="text-3xl font-bold leading-tight">
            {{ article.title }}
          </CardTitle>
          <div class="flex gap-4 text-muted-foreground text-sm pt-2">
            <span 
              class="px-3 py-1 rounded-full text-xs font-medium"
              :class="{
                'bg-yellow-100 text-yellow-800': article.status === 'DRAFT',
                'bg-green-100 text-green-800': article.status === 'PUBLISHED',
                'bg-gray-100 text-gray-800': article.status === 'ARCHIVED',
              }"
            >
              {{ article.status === 'DRAFT' ? '임시저장' : article.status === 'PUBLISHED' ? '발행됨' : '보관됨' }}
            </span>
            <span>{{ formatDate(article.regDt) }}</span>
            <span>조회 {{ article.viewCount }}</span>
          </div>
        </CardHeader>
        <CardContent>
          <div class="article-body prose max-w-none" v-html="article.content" />
        </CardContent>
      </Card>
    </template>
  </div>
</template>

<style scoped>
.animate-spin {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.article-body {
  @apply leading-relaxed text-foreground;
}

.article-body :deep(h1),
.article-body :deep(h2),
.article-body :deep(h3) {
  @apply mt-8 mb-4 font-semibold;
}

.article-body :deep(h1) { @apply text-2xl; }
.article-body :deep(h2) { @apply text-xl; }
.article-body :deep(h3) { @apply text-lg; }

.article-body :deep(p) {
  @apply mb-4;
}

.article-body :deep(blockquote) {
  @apply border-l-4 border-primary bg-muted p-4 my-6 rounded-r-lg italic;
}

.article-body :deep(pre) {
  @apply bg-slate-800 text-slate-100 p-5 rounded-xl overflow-x-auto my-6;
}

.article-body :deep(table) {
  @apply w-full border-collapse my-6;
}

.article-body :deep(th),
.article-body :deep(td) {
  @apply border border-border p-3 text-left;
}

.article-body :deep(th) {
  @apply bg-muted font-semibold;
}

.article-body :deep(img) {
  @apply max-w-full h-auto rounded-lg my-4;
}
</style>

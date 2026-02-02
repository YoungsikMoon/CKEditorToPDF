<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ArticleEditor } from '@/features/article-editor';
import { PdfLivePreviewButton } from '@/features/pdf-export';
import { articleApi, type CreateArticleRequest } from '@/entities/article';
import { Button } from '@/shared/ui';
import { Card, CardHeader, CardTitle, CardContent } from '@/shared/ui';

const router = useRouter();
const route = useRoute();

const isEdit = computed(() => !!route.params.id);
const articleId = computed(() => Number(route.params.id));

const title = ref('');
const content = ref('');
const loading = ref(false);
const saving = ref(false);
const error = ref('');

// 수정 모드일 때 기존 데이터 로드
const fetchArticle = async () => {
  if (!isEdit.value) return;

  loading.value = true;
  try {
    const response = await articleApi.getArticle(articleId.value);
    title.value = response.data.title;
    content.value = response.data.content;
  } catch {
    error.value = '게시글을 불러오는 데 실패했습니다.';
  } finally {
    loading.value = false;
  }
};

// 저장
const handleSubmit = async () => {
  if (!title.value.trim()) {
    error.value = '제목을 입력하세요.';
    return;
  }
  if (!content.value.trim()) {
    error.value = '내용을 입력하세요.';
    return;
  }

  saving.value = true;
  error.value = '';

  try {
    const data: CreateArticleRequest = {
      title: title.value,
      content: content.value,
    };

    if (isEdit.value) {
      await articleApi.updateArticle(articleId.value, data);
    } else {
      await articleApi.createArticle(data);
    }

    router.push('/articles');
  } catch (e: unknown) {
    const err = e as { response?: { data?: { message?: string } } };
    error.value = err.response?.data?.message || '저장에 실패했습니다.';
  } finally {
    saving.value = false;
  }
};

// 취소
const handleCancel = () => {
  router.back();
};

onMounted(fetchArticle);
</script>

<template>
  <div class="max-w-5xl mx-auto p-5">
    <!-- Header -->
    <Card class="mb-6">
      <CardHeader>
        <CardTitle class="text-2xl">
          {{ isEdit ? '게시글 수정' : '새 게시글' }}
        </CardTitle>
      </CardHeader>
    </Card>

    <!-- Loading -->
    <div v-if="loading" class="flex items-center justify-center py-16 text-muted-foreground">
      <div class="w-6 h-6 border-2 border-border border-t-primary rounded-full animate-spin mr-3" />
      로딩 중...
    </div>

    <!-- Form -->
    <Card v-else>
      <CardContent class="pt-6">
        <form @submit.prevent="handleSubmit">
          <!-- Error -->
          <div v-if="error" class="bg-destructive/10 text-destructive p-3 rounded-lg mb-4">
            {{ error }}
          </div>

          <!-- Title -->
          <div class="mb-5">
            <label for="title" class="block mb-2 font-medium text-foreground">제목</label>
            <input
              id="title"
              v-model="title"
              type="text"
              placeholder="제목을 입력하세요"
              class="w-full p-3 border border-input rounded-lg text-base bg-background text-foreground focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent"
            />
          </div>

          <!-- Content -->
          <div class="mb-5">
            <label class="block mb-2 font-medium text-foreground">내용</label>
            <ArticleEditor v-model="content" />
          </div>

          <!-- Actions -->
          <div class="flex justify-between gap-3">
            <PdfLivePreviewButton :html-content="content" :title="title || '미리보기'" />
            <div class="flex gap-3">
              <Button variant="outline" type="button" @click="handleCancel">
                취소
              </Button>
              <Button type="submit" :loading="saving" :disabled="saving">
                {{ saving ? '저장 중...' : isEdit ? '수정' : '저장' }}
              </Button>
            </div>
          </div>
        </form>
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

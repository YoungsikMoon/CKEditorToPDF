import { apiClient } from '@/shared/api';
import type { Article, CreateArticleRequest } from '../model';

/**
 * Article API 모듈
 * - shared/api 인스턴스 사용
 * - 타입은 model에서 import
 */
export const articleApi = {
    // 게시글 목록 조회
    getArticles: (cursor?: number, size: number = 20) =>
        apiClient.get<Article[]>('/articles', { params: { cursor, size } }),

    // 게시글 단건 조회
    getArticle: (id: number) =>
        apiClient.get<Article>(`/articles/${id}`),

    // 게시글 생성
    createArticle: (data: CreateArticleRequest) =>
        apiClient.post<Article>('/articles', data),

    // 게시글 수정
    updateArticle: (id: number, data: CreateArticleRequest) =>
        apiClient.put<Article>(`/articles/${id}`, data),

    // 게시글 발행
    publishArticle: (id: number) =>
        apiClient.post<Article>(`/articles/${id}/publish`),

    // 게시글 삭제
    deleteArticle: (id: number) =>
        apiClient.delete(`/articles/${id}`),

    // 게시글 검색
    searchArticles: (keyword: string, cursor?: number, size: number = 20) =>
        apiClient.get<Article[]>('/articles/search', { params: { keyword, cursor, size } }),

    // PDF 다운로드
    downloadPdf: (id: number, pageSize: string = 'A4', orientation: string = 'portrait') =>
        apiClient.get(`/articles/${id}/pdf`, {
            params: { pageSize, orientation },
            responseType: 'blob',
        }),

    // PDF 서비스 상태 확인
    getPdfStatus: () =>
        apiClient.get<{ available: boolean; engine: string }>('/articles/pdf/status'),
};

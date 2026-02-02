/**
 * Article 도메인 타입 정의
 */
export interface Article {
    id: number;
    companySeq: number;
    categoryId: number | null;
    authorId: number;
    title: string;
    content: string;
    status: ArticleStatus;
    isPinned: boolean;
    isPrivate: boolean;
    viewCount: number;
    publishedAt: string | null;
    regDt: string;
    updDt: string | null;
}

export type ArticleStatus = 'DRAFT' | 'PUBLISHED' | 'ARCHIVED';

export interface CreateArticleRequest {
    title: string;
    content: string;
    categoryId?: number;
}

export interface ArticleListItem {
    id: number;
    title: string;
    status: ArticleStatus;
    viewCount: number;
    regDt: string;
}

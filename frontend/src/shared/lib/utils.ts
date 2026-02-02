import { type ClassValue, clsx } from 'clsx'
import { twMerge } from 'tailwind-merge'

/**
 * Tailwind CSS 클래스 머지 유틸리티
 * shadcn-vue 표준
 */
export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs))
}

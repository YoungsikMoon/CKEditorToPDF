<script setup lang="ts">
import { ref, watch } from "vue";
import { Ckeditor } from "@ckeditor/ckeditor5-vue";
import {
  ClassicEditor,
  Essentials,
  Paragraph,
  Bold,
  Italic,
  Underline,
  Strikethrough,
  Heading,
  Font,
  Alignment,
  List,
  ListProperties,
  TodoList,
  Indent,
  IndentBlock,
  Link,
  AutoLink,
  Image,
  ImageCaption,
  ImageResize,
  ImageStyle,
  ImageToolbar,
  Table,
  TableToolbar,
  TableProperties,
  TableCellProperties,
  BlockQuote,
  CodeBlock,
  HorizontalLine,
  MediaEmbed,
  FindAndReplace,
  Undo,
  PasteFromOffice,
  // 추가 무료 플러그인
  Highlight,
  Subscript,
  Superscript,
  SpecialCharacters,
  SpecialCharactersEssentials,
  RemoveFormat,
  ShowBlocks,
  WordCount,
  PageBreak,
  TextTransformation,
  SourceEditing,
} from "ckeditor5";

// 한글 번역
import koTranslations from "ckeditor5/translations/ko.js";
import "ckeditor5/ckeditor5.css";

// Props
interface Props {
  modelValue: string;
  placeholder?: string;
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: "",
  placeholder: "내용을 입력하세요...",
});

// Emits
const emit = defineEmits<{
  "update:modelValue": [value: string];
}>();

// 에디터 참조
const editor = ClassicEditor;
const editorConfig = {
  licenseKey: "GPL",
  plugins: [
    Essentials,
    Paragraph,
    Bold,
    Italic,
    Underline,
    Strikethrough,
    Heading,
    Font,
    Alignment,
    List,
    ListProperties,
    TodoList,
    Indent,
    IndentBlock,
    Link,
    AutoLink,
    Image,
    ImageCaption,
    ImageResize,
    ImageStyle,
    ImageToolbar,
    Table,
    TableToolbar,
    TableProperties,
    TableCellProperties,
    BlockQuote,
    CodeBlock,
    HorizontalLine,
    MediaEmbed,
    FindAndReplace,
    Undo,
    PasteFromOffice,
    // 추가 무료 플러그인
    Highlight,
    Subscript,
    Superscript,
    SpecialCharacters,
    SpecialCharactersEssentials,
    RemoveFormat,
    ShowBlocks,
    WordCount,
    PageBreak,
    TextTransformation,
    SourceEditing,
  ],
  toolbar: {
    items: [
      "undo",
      "redo",
      "|",
      "sourceEditing",
      "showBlocks",
      "|",
      "heading",
      "|",
      "fontSize",
      "fontColor",
      "fontBackgroundColor",
      "highlight",
      "|",
      "bold",
      "italic",
      "underline",
      "strikethrough",
      "subscript",
      "superscript",
      "removeFormat",
      "|",
      "alignment",
      "|",
      "bulletedList",
      "numberedList",
      "todoList",
      "outdent",
      "indent",
      "|",
      "link",
      "insertImage",
      "insertTable",
      "blockQuote",
      "codeBlock",
      "horizontalLine",
      "pageBreak",
      "specialCharacters",
      "mediaEmbed",
      "|",
      "findAndReplace",
    ],
    shouldNotGroupWhenFull: true,
  },
  heading: {
    options: [
      { model: "paragraph", title: "본문", class: "ck-heading_paragraph" },
      {
        model: "heading1",
        view: "h1",
        title: "제목 1",
        class: "ck-heading_heading1",
      },
      {
        model: "heading2",
        view: "h2",
        title: "제목 2",
        class: "ck-heading_heading2",
      },
      {
        model: "heading3",
        view: "h3",
        title: "제목 3",
        class: "ck-heading_heading3",
      },
    ],
  },
  fontSize: {
    options: [10, 12, 14, "default", 18, 20, 24, 28, 32],
    supportAllValues: true,
  },
  image: {
    toolbar: [
      "imageStyle:inline",
      "imageStyle:block",
      "imageStyle:side",
      "|",
      "toggleImageCaption",
      "imageTextAlternative",
    ],
  },
  table: {
    contentToolbar: [
      "tableColumn",
      "tableRow",
      "mergeTableCells",
      "|",
      "tableProperties",
      "tableCellProperties",
    ],
  },
  link: {
    addTargetToExternalLinks: true,
    defaultProtocol: "https://",
  },
  list: {
    properties: {
      styles: true,
      startIndex: true,
      reversed: true,
    },
  },
  placeholder: props.placeholder,
  language: "ko",
  translations: [koTranslations],
};

// 로컬 데이터
const localContent = ref(props.modelValue);
const isA4ViewMode = ref(false);

// A4 뷰 모드 토글
const toggleA4Mode = () => {
  isA4ViewMode.value = !isA4ViewMode.value;
};

// v-model 동기화
watch(
  () => props.modelValue,
  (newValue) => {
    if (newValue !== localContent.value) {
      localContent.value = newValue;
    }
  },
);

watch(localContent, (newValue) => {
  emit("update:modelValue", newValue);
});
</script>

<template>
  <div class="article-editor-wrapper">
    <!-- A4 뷰 모드 토글 버튼 -->
    <div class="editor-toolbar-custom">
      <button
        type="button"
        class="a4-toggle-btn"
        :class="{ active: isA4ViewMode }"
        @click="toggleA4Mode"
      >
        <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor">
          <path d="M2 0a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V2a2 2 0 0 0-2-2H2zm0 1h12a1 1 0 0 1 1 1v12a1 1 0 0 1-1 1H2a1 1 0 0 1-1-1V2a1 1 0 0 1 1-1z"/>
          <path d="M3 3h10v1H3V3zm0 3h10v1H3V6zm0 3h10v1H3V9z"/>
        </svg>
        <span>{{ isA4ViewMode ? 'A4 용지 뷰 ON' : 'A4 용지 뷰' }}</span>
      </button>
      <span v-if="isA4ViewMode" class="a4-hint">
        점선: 페이지 경계 (약 297mm 높이)
      </span>
    </div>

    <!-- 에디터 -->
    <div class="article-editor" :class="{ 'a4-view-mode': isA4ViewMode }">
      <Ckeditor
        v-model="localContent"
        :editor="editor"
        :config="editorConfig as any"
      />
    </div>
  </div>
</template>

<style scoped>
/* 에디터 래퍼 */
.article-editor-wrapper {
  width: 100%;
}

/* 커스텀 툴바 */
.editor-toolbar-custom {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  background: linear-gradient(to right, #f8fafc, #f1f5f9);
  border: 1px solid #e2e8f0;
  border-bottom: none;
  border-radius: 8px 8px 0 0;
}

.a4-toggle-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  font-size: 13px;
  font-weight: 500;
  color: #475569;
  background: white;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
}

.a4-toggle-btn:hover {
  background: #f1f5f9;
  border-color: #94a3b8;
}

.a4-toggle-btn.active {
  color: white;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  border-color: transparent;
  box-shadow: 0 2px 8px rgba(99, 102, 241, 0.3);
}

.a4-hint {
  font-size: 12px;
  color: #8b5cf6;
  font-weight: 500;
}

/* 기본 에디터 스타일 */
.article-editor {
  width: 100%;
  min-height: 500px;
}

.article-editor :deep(.ck-editor__editable) {
  min-height: 500px;
  font-family: "Noto Sans KR", sans-serif;
  font-size: 16px;
  line-height: 1.8;
}

.article-editor :deep(.ck-toolbar) {
  flex-wrap: wrap;
}

/* A4 뷰 모드 */
.article-editor.a4-view-mode {
  display: flex;
  justify-content: center;
  background: #f1f5f9;
  padding: 20px;
  border: 1px solid #e2e8f0;
}

.article-editor.a4-view-mode :deep(.ck.ck-editor) {
  width: 210mm; /* A4 너비 */
  max-width: 210mm;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.article-editor.a4-view-mode :deep(.ck-editor__editable) {
  /* A4 용지 스타일 */
  background: white;
  padding: 20mm 15mm !important;
  
  /* 페이지 경계선 표시 (297mm = A4 높이) */
  background-image: repeating-linear-gradient(
    to bottom,
    transparent 0,
    transparent calc(297mm - 1px),
    #e879f9 calc(297mm - 1px),
    #e879f9 297mm
  );
  background-size: 100% 297mm;
  
  /* 페이지 경계 점선 스타일 */
  position: relative;
}

/* A4 모드 페이지 마커 */
.article-editor.a4-view-mode :deep(.ck-editor__editable)::before {
  content: "Page 1";
  position: absolute;
  top: 5px;
  right: 10px;
  font-size: 10px;
  color: #a855f7;
  opacity: 0.7;
}

.article-editor :deep(.ck-content h1) {
  font-size: 2em;
  font-weight: 700;
}

.article-editor :deep(.ck-content h2) {
  font-size: 1.5em;
  font-weight: 600;
}

.article-editor :deep(.ck-content h3) {
  font-size: 1.25em;
  font-weight: 500;
}

.article-editor :deep(.ck-content blockquote) {
  border-left: 4px solid #3b82f6;
  background: #f8fafc;
  padding: 1em 1.5em;
  margin: 1em 0;
}

.article-editor :deep(.ck-content pre) {
  background: #1e293b;
  color: #e2e8f0;
  padding: 1em;
  border-radius: 8px;
}

.article-editor :deep(.ck-content table) {
  border-collapse: collapse;
  width: 100%;
}

.article-editor :deep(.ck-content table td),
.article-editor :deep(.ck-content table th) {
  border: 1px solid #e2e8f0;
  padding: 0.5em 1em;
}

.article-editor :deep(.ck-content img) {
  max-width: 100%;
  height: auto;
}

/* 글머리 기호 (Bullet List) 스타일 */
.article-editor :deep(.ck-content ul) {
  list-style-type: disc;
  padding-left: 2em;
  margin: 0.5em 0;
}

.article-editor :deep(.ck-content ol) {
  list-style-type: decimal;
  padding-left: 2em;
  margin: 0.5em 0;
}

.article-editor :deep(.ck-content li) {
  margin: 0.25em 0;
}

/* 중첩 리스트 스타일 */
.article-editor :deep(.ck-content ul ul) {
  list-style-type: circle;
}

.article-editor :deep(.ck-content ul ul ul) {
  list-style-type: square;
}

/* 페이지 나눔 표시 */
.article-editor :deep(.ck-content .page-break) {
  page-break-after: always;
  border-top: 2px dashed #a855f7;
  margin: 20px 0;
  position: relative;
}

.article-editor :deep(.ck-content .page-break::after) {
  content: "페이지 나눔";
  position: absolute;
  top: -10px;
  left: 50%;
  transform: translateX(-50%);
  background: white;
  padding: 0 10px;
  font-size: 11px;
  color: #a855f7;
}
</style>


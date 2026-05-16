export const LANGUAGES = [
  { code: 'zh', name: '中文', nativeName: '中文' },
  { code: 'en', name: '英语', nativeName: 'English' },
  { code: 'ja', name: '日语', nativeName: '日本語' },
  { code: 'ko', name: '韩语', nativeName: '한국어' },
  { code: 'fr', name: '法语', nativeName: 'Français' },
  { code: 'de', name: '德语', nativeName: 'Deutsch' },
  { code: 'es', name: '西班牙语', nativeName: 'Español' },
];

export const DEFAULT_CONFIG = {
  llm: {
    endpoint: 'https://api.openai.com/v1/chat/completions',
    apiKey: '',
    model: 'gpt-4',
    temperature: 0.3,
    maxTokens: 2000,
  },
  systemPrompt: '你是一个专业的翻译助手。请将以下{source_lang}文本翻译成{target_lang}，保持原文的语气和风格，只返回翻译结果，不要添加任何解释或注释。\n\n原文：{text}',
  theme: 'dark',
  lastSourceLang: 'zh',
  lastTargetLang: 'en',
};

export const PRESET_PROMPTS = [
  {
    name: '专业翻译',
    prompt: '你是一个专业的翻译助手。请将以下{source_lang}文本翻译成{target_lang}，保持原文的语气和风格，只返回翻译结果，不要添加任何解释或注释。\n\n原文：{text}',
  },
  {
    name: '口语化翻译',
    prompt: '请将以下{source_lang}文本翻译成口语化的{target_lang}，使用日常用语，让翻译更自然流畅。只返回翻译结果。\n\n原文：{text}',
  },
  {
    name: '技术文档翻译',
    prompt: '请将以下{source_lang}技术文档翻译成{target_lang}，保持专业术语的准确性，格式保持一致。只返回翻译结果。\n\n原文：{text}',
  },
  {
    name: '文学翻译',
    prompt: '请将以下{source_lang}文本翻译成优美的{target_lang}，注重文学性和艺术感，传达原文的意境。只返回翻译结果。\n\n原文：{text}',
  },
];

export const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

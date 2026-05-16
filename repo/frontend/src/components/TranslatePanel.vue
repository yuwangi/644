<template>
  <div class="card">
    <div class="flex flex-col space-y-6">
      <!-- Source section -->
      <div>
        <div class="flex items-center justify-between mb-3">
          <LanguageSelector
            v-model="localSourceLang"
            :options="languages"
            label="源语言"
            :disabled="isLoading"
          />
        </div>
        <div class="relative">
          <textarea
            v-model="sourceText"
            class="textarea-field"
            :class="{ 'border-red-500': isTextTooLong }"
            placeholder="输入要翻译的文本..."
            :disabled="isLoading"
            @input="updateCharCount"
            maxlength="5000"
          ></textarea>
          <div class="absolute bottom-3 right-3 text-xs" :class="isTextTooLong ? 'text-red-500 font-semibold' : 'text-gray-500'">
            {{ charCount }} / 5000 字符
          </div>
        </div>
        <div class="flex gap-2 mt-3">
          <button
            @click="clearSource"
            class="btn btn-secondary text-sm py-2"
            :disabled="!sourceText || isLoading"
          >
            清空
          </button>
        </div>
        <div v-if="isTextTooLong" class="mt-2 text-sm text-red-500 flex items-center gap-1">
          <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
          </svg>
          文本超过最大长度限制（5000字符）
        </div>
      </div>

      <!-- Control buttons -->
      <div class="flex items-center justify-center gap-4">
        <button
          @click="performTranslate"
          class="btn btn-primary min-w-[200px]"
          :disabled="!sourceText || isLoading || !config.llm.apiKey || isTextTooLong"
        >
          <LoadingSpinner v-if="isLoading" class="inline-block mr-2" />
          <span v-else>
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 inline-block mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" />
            </svg>
          </span>
          {{ isLoading ? '翻译中...' : isTextTooLong ? '文本过长' : '翻译' }}
        </button>
        <button
          @click="swapLanguages"
          class="p-3 rounded-lg bg-gray-200 dark:bg-gray-700 hover:bg-gray-300 dark:hover:bg-gray-600 transition-colors"
          :disabled="isLoading"
          title="交换语言"
        >
          <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-gray-700 dark:text-gray-300" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 16V4m0 0L3 8m4-4l4 4m6 0v12m0 0l4-4m-4 4l-4-4" />
          </svg>
        </button>
      </div>

      <!-- Target section -->
      <div>
        <div class="flex items-center justify-between mb-3">
          <LanguageSelector
            v-model="localTargetLang"
            :options="languages"
            label="目标语言"
            :disabled="isLoading"
          />
        </div>
        <div class="relative">
          <textarea
            v-model="translatedText"
            class="textarea-field bg-gray-50 dark:bg-gray-900/50"
            placeholder="翻译结果将显示在这里..."
            readonly
          ></textarea>
          <div v-if="usageInfo" class="absolute bottom-3 left-3 text-xs text-gray-500">
            Tokens: {{ usageInfo.totalTokens }}
          </div>
        </div>
        <div class="flex gap-2 mt-3">
          <button
            @click="copyResult"
            class="btn btn-secondary text-sm py-2"
            :disabled="!translatedText"
          >
            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 inline-block mr-1" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z" />
            </svg>
            {{ copied ? '已复制!' : '复制结果' }}
          </button>
        </div>
      </div>

      <!-- Error message -->
      <div v-if="error" class="p-4 bg-red-100 dark:bg-red-900/30 border border-red-300 dark:border-red-700 rounded-lg">
        <p class="text-red-800 dark:text-red-200 text-sm">
          <strong>错误:</strong> {{ error }}
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import { copyToClipboard } from '../utils/helpers';
import { LANGUAGES } from '../utils/constants';
import { useTranslate } from '../composables/useTranslate';
import LanguageSelector from './LanguageSelector.vue';
import LoadingSpinner from './LoadingSpinner.vue';

const props = defineProps({
  config: {
    type: Object,
    required: true,
  },
  sourceLang: {
    type: String,
    required: true,
  },
  targetLang: {
    type: String,
    required: true,
  },
});

const emit = defineEmits(['update:sourceLang', 'update:targetLang']);

const languages = LANGUAGES;
const { isLoading, error, translate } = useTranslate();

const localSourceLang = ref(props.sourceLang);
const localTargetLang = ref(props.targetLang);
const sourceText = ref('');
const translatedText = ref('');
const usageInfo = ref(null);
const copied = ref(false);
const charCount = computed(() => sourceText.value.length);
const isTextTooLong = computed(() => sourceText.value.length > 5000);

// Watch for language changes
import { watch } from 'vue';
watch(localSourceLang, (newVal) => emit('update:sourceLang', newVal));
watch(localTargetLang, (newVal) => emit('update:targetLang', newVal));

const updateCharCount = () => {
  // Reactive update
};

const clearSource = () => {
  sourceText.value = '';
  translatedText.value = '';
  usageInfo.value = null;
};

const performTranslate = async () => {
  if (!sourceText.value.trim()) return;

  try {
    const response = await translate(
      sourceText.value,
      localSourceLang.value,
      localTargetLang.value,
      props.config.llm,
      props.config.systemPrompt
    );

    if (response.success) {
      translatedText.value = response.translatedText;
      usageInfo.value = response.usage;
    }
  } catch (err) {
    console.error('Translation failed:', err);
  }
};

const swapLanguages = () => {
  [localSourceLang.value, localTargetLang.value] = [localTargetLang.value, localSourceLang.value];
  [sourceText.value, translatedText.value] = [translatedText.value, sourceText.value];
  usageInfo.value = null;
};

const copyResult = async () => {
  try {
    await copyToClipboard(translatedText.value);
    copied.value = true;
    setTimeout(() => {
      copied.value = false;
    }, 2000);
  } catch (err) {
    console.error('Copy failed:', err);
  }
};
</script>

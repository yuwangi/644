<template>
  <div class="space-y-6">
    <!-- API Endpoint -->
    <div>
      <label class="label">API Endpoint</label>
      <input
        :value="localConfig.endpoint"
        @input="handleInput('endpoint', $event.target.value)"
        type="url"
        class="input-field"
        placeholder="https://api.openai.com/v1/chat/completions"
      />
    </div>

    <!-- API Key -->
    <div>
      <label class="label">API Key</label>
      <div class="relative">
        <input
          :value="localConfig.apiKey"
          @input="handleInput('apiKey', $event.target.value)"
          :type="showApiKey ? 'text' : 'password'"
          class="input-field pr-12"
          placeholder="sk-..."
        />
        <button
          @click="showApiKey = !showApiKey"
          type="button"
          class="absolute right-3 top-1/2 -translate-y-1/2 text-gray-500 hover:text-gray-700 dark:text-gray-400 dark:hover:text-gray-200"
        >
          <svg v-if="!showApiKey" xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
          </svg>
          <svg v-else xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l3.59 3.59m0 0A9.953 9.953 0 0112 5c4.478 0 8.268 2.943 9.543 7a10.025 10.025 0 01-4.132 5.411m0 0L21 21" />
          </svg>
        </button>
      </div>
    </div>

    <!-- Model -->
    <div>
      <label class="label">模型名称</label>
      <input
        :value="localConfig.model"
        @input="handleInput('model', $event.target.value)"
        type="text"
        class="input-field"
        placeholder="gpt-4"
      />
    </div>

    <!-- Temperature -->
    <div>
      <label class="label">
        Temperature: {{ localConfig.temperature }}
      </label>
      <input
        :value="localConfig.temperature"
        @input="handleSliderInput('temperature', $event.target.value)"
        type="range"
        min="0"
        max="2"
        step="0.1"
        class="w-full h-2 bg-gray-200 dark:bg-gray-700 rounded-lg appearance-none cursor-pointer accent-primary-500"
      />
      <div class="flex justify-between text-xs text-gray-500 mt-1">
        <span>精确 (0)</span>
        <span>平衡 (1)</span>
        <span>创造 (2)</span>
      </div>
    </div>

    <!-- Max Tokens -->
    <div>
      <label class="label">最大 Token 数</label>
      <input
        :value="localConfig.maxTokens"
        @input="handleInput('maxTokens', $event.target.value)"
        type="number"
        min="100"
        max="4000"
        step="100"
        class="input-field"
        placeholder="2000"
      />
    </div>

    <!-- Action buttons -->
    <div class="flex gap-3 pt-4">
      <button @click="saveConfig" class="btn btn-primary flex-1">
        保存配置
      </button>
      <button @click="testConnection" class="btn btn-secondary" :disabled="isTesting">
        {{ isTesting ? '测试中...' : '测试连接' }}
      </button>
    </div>

    <!-- Test result -->
    <div v-if="testResult" class="p-3 rounded-lg" :class="testResult.success ? 'bg-green-100 dark:bg-green-900/30 text-green-800 dark:text-green-200' : 'bg-red-100 dark:bg-red-900/30 text-red-800 dark:text-red-200'">
      {{ testResult.message }}
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue';
import { api } from '../services/api';

const props = defineProps({
  modelValue: {
    type: Object,
    required: true,
  },
});

const emit = defineEmits(['update:modelValue', 'save']);

const showApiKey = ref(false);
const isTesting = ref(false);
const testResult = ref(null);
const localConfig = ref({ ...props.modelValue });

// Debounce timer
let debounceTimer = null;

watch(() => props.modelValue, (newVal) => {
  localConfig.value = { ...newVal };
}, { deep: true });

const handleInput = (field, value) => {
  // Clear previous timer
  if (debounceTimer) {
    clearTimeout(debounceTimer);
  }
  
  // Update local value immediately for UI
  localConfig.value[field] = value;
  
  // Debounce emit to parent (300ms delay)
  debounceTimer = setTimeout(() => {
    const updated = { ...localConfig.value };
    if (field === 'maxTokens') {
      updated[field] = parseInt(value) || 2000;
    }
    emit('update:modelValue', updated);
  }, 300);
};

const handleSliderInput = (field, value) => {
  const numValue = parseFloat(value);
  localConfig.value[field] = numValue;
  emit('update:modelValue', { ...localConfig.value, [field]: numValue });
};

const saveConfig = () => {
  emit('save', localConfig.value);
  testResult.value = { success: true, message: '配置已保存' };
  setTimeout(() => {
    testResult.value = null;
  }, 3000);
};

const testConnection = async () => {
  isTesting.value = true;
  testResult.value = null;

  try {
    const response = await api.translate({
      text: 'Hello',
      sourceLang: 'en',
      targetLang: 'zh',
      llmConfig: localConfig.value,
      systemPrompt: '请翻译: {text}',
    });

    if (response.success) {
      testResult.value = {
        success: true,
        message: '✓ 连接成功！大模型响应正常',
      };
    } else {
      testResult.value = {
        success: false,
        message: '✗ 测试失败: ' + response.error,
      };
    }
  } catch (error) {
    testResult.value = {
      success: false,
      message: '✗ 连接失败: ' + error.message,
    };
  } finally {
    isTesting.value = false;
  }
};
</script>

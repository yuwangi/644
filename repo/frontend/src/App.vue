<template>
  <div :class="theme === 'dark' ? 'gradient-bg' : 'gradient-bg-light'" class="min-h-screen transition-colors duration-300">
    <!-- Header -->
    <header class="border-b border-gray-200 dark:border-gray-700 bg-white/80 dark:bg-gray-800/80 backdrop-blur-sm sticky top-0 z-10">
      <div class="container mx-auto px-4 py-4">
        <div class="flex items-center justify-between">
          <h1 class="text-3xl font-bold text-gradient">
            AI 翻译助手
          </h1>
          <div class="flex items-center gap-3">
            <button
              @click="showSettings = true"
              class="flex items-center gap-2 px-4 py-2 rounded-lg bg-primary-500 hover:bg-primary-600 text-white transition-colors shadow-md hover:shadow-lg"
              title="打开设置"
            >
              <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
              </svg>
              <span class="hidden sm:inline">设置</span>
            </button>
            <ThemeToggle :theme="theme" @toggle="toggleTheme" />
          </div>
        </div>
      </div>
    </header>

    <!-- Main Content -->
    <main class="container mx-auto px-4 py-8">
      <div class="max-w-7xl mx-auto">
        <!-- Translation Panel -->
        <div class="mb-8">
          <TranslatePanel
            v-if="config"
            :config="config"
            v-model:source-lang="config.lastSourceLang"
            v-model:target-lang="config.lastTargetLang"
          />
        </div>

        <!-- API Key Notice -->
        <div v-if="!config?.llm?.apiKey" class="mt-6">
          <div class="card bg-yellow-50 dark:bg-yellow-900/20 border-yellow-200 dark:border-yellow-700">
            <div class="flex items-start gap-3">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6 text-yellow-600 dark:text-yellow-400 flex-shrink-0 mt-0.5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
              </svg>
              <div>
                <h3 class="font-semibold text-yellow-800 dark:text-yellow-200 mb-1">
                  需要配置 API Key
                </h3>
                <p class="text-sm text-yellow-700 dark:text-yellow-300">
                  请点击右上角的"设置"按钮，填写您的 API Key 和相关配置，然后点击"测试连接"确保配置正确。
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- Settings Modal -->
    <Modal v-if="showSettings" title="设置" @close="showSettings = false">
      <div class="space-y-8">
        <!-- LLM Config Section -->
        <div>
          <h3 class="text-lg font-semibold text-gray-900 dark:text-white mb-4 flex items-center gap-2">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-primary-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 3v2m6-2v2M9 19v2m6-2v2M5 9H3m2 6H3m18-6h-2m2 6h-2M7 19h10a2 2 0 002-2V7a2 2 0 00-2-2H7a2 2 0 00-2 2v10a2 2 0 002 2zM9 9h6v6H9V9z" />
            </svg>
            大模型配置
          </h3>
          <ConfigPanel
            v-if="config"
            v-model="config.llm"
            @save="handleConfigSave"
          />
        </div>

        <hr class="border-gray-200 dark:border-gray-700" />

        <!-- Prompt Editor Section -->
        <div>
          <h3 class="text-lg font-semibold text-gray-900 dark:text-white mb-4 flex items-center gap-2">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-secondary-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
            </svg>
            提示词设置
          </h3>
          <PromptEditor
            v-if="config"
            v-model="config.systemPrompt"
            @save="handlePromptSave"
          />
        </div>
      </div>
    </Modal>

    <!-- Footer -->
    <footer class="mt-16 py-6 text-center text-sm text-gray-600 dark:text-gray-400">
      <p>AI 翻译助手 | 由大语言模型驱动</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue';
import { useTheme } from './composables/useTheme';
import { useStorage } from './composables/useStorage';
import ThemeToggle from './components/ThemeToggle.vue';
import TranslatePanel from './components/TranslatePanel.vue';
import ConfigPanel from './components/ConfigPanel.vue';
import PromptEditor from './components/PromptEditor.vue';
import Modal from './components/Modal.vue';

const { theme, toggleTheme } = useTheme();
const { config, saveConfig } = useStorage();
const showSettings = ref(false);

// Auto-save on config changes (debounced)
let saveTimer = null;
watch(config, (newConfig) => {
  if (newConfig) {
    if (saveTimer) {
      clearTimeout(saveTimer);
    }
    saveTimer = setTimeout(() => {
      saveConfig(newConfig);
    }, 1000);
  }
}, { deep: true });

const handleConfigSave = (llmConfig) => {
  if (config.value) {
    config.value.llm = llmConfig;
    saveConfig(config.value);
  }
};

const handlePromptSave = (prompt) => {
  if (config.value) {
    config.value.systemPrompt = prompt;
    saveConfig(config.value);
  }
};
</script>

<template>
  <div class="space-y-6">
    <!-- Preset selector -->
    <div>
      <label class="label">预设模板</label>
      <select
        v-model="selectedPreset"
        @change="applyPreset"
        class="select-field"
      >
        <option value="">自定义</option>
        <option v-for="preset in presets" :key="preset.name" :value="preset.name">
          {{ preset.name }}
        </option>
      </select>
    </div>

    <!-- Prompt editor -->
    <div>
      <label class="label">
        系统提示词
        <span class="text-xs text-gray-500 ml-2">
          可用变量: {source_lang}, {target_lang}, {text}
        </span>
      </label>
      <textarea
        :value="localPrompt"
        @input="onPromptInput"
        class="textarea-field"
        placeholder="输入系统提示词..."
        rows="8"
      ></textarea>
    </div>

    <!-- Action buttons -->
    <div class="flex gap-3">
      <button @click="savePrompt" class="btn btn-primary flex-1">
        保存提示词
      </button>
      <button @click="resetPrompt" class="btn btn-secondary">
        重置为默认
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue';
import { PRESET_PROMPTS, DEFAULT_CONFIG } from '../utils/constants';

const props = defineProps({
  modelValue: {
    type: String,
    required: true,
  },
});

const emit = defineEmits(['update:modelValue', 'save']);

const presets = PRESET_PROMPTS;
const selectedPreset = ref('');
const localPrompt = ref(props.modelValue);

// Debounce timer
let debounceTimer = null;

watch(() => props.modelValue, (newVal) => {
  localPrompt.value = newVal;
  const matchedPreset = presets.find(p => p.prompt === newVal);
  selectedPreset.value = matchedPreset ? matchedPreset.name : '';
});

const onPromptInput = (event) => {
  const value = event.target.value;
  selectedPreset.value = '';
  localPrompt.value = value;
  
  // Clear previous timer
  if (debounceTimer) {
    clearTimeout(debounceTimer);
  }
  
  // Debounce emit (500ms for textarea)
  debounceTimer = setTimeout(() => {
    emit('update:modelValue', value);
  }, 500);
};

const applyPreset = () => {
  if (selectedPreset.value) {
    const preset = presets.find(p => p.name === selectedPreset.value);
    if (preset) {
      localPrompt.value = preset.prompt;
      emit('update:modelValue', preset.prompt);
    }
  }
};

const savePrompt = () => {
  emit('save', localPrompt.value);
};

const resetPrompt = () => {
  localPrompt.value = DEFAULT_CONFIG.systemPrompt;
  selectedPreset.value = '';
  emit('update:modelValue', localPrompt.value);
};
</script>

import { ref } from 'vue';
import { api } from '../services/api';
import { storage } from '../services/storage';

export function useTranslate() {
  const isLoading = ref(false);
  const error = ref(null);
  const result = ref(null);

  const translate = async (text, sourceLang, targetLang, llmConfig, systemPrompt) => {
    isLoading.value = true;
    error.value = null;
    result.value = null;

    try {
      const response = await api.translate({
        text,
        sourceLang,
        targetLang,
        llmConfig,
        systemPrompt,
      });

      if (response.success) {
        result.value = response;
        
        // Save to history
        storage.saveHistory({
          sourceLang,
          targetLang,
          sourceText: text,
          translatedText: response.translatedText,
        });
      } else {
        error.value = response.error || 'Translation failed';
      }

      return response;
    } catch (err) {
      error.value = err.message;
      throw err;
    } finally {
      isLoading.value = false;
    }
  };

  return {
    isLoading,
    error,
    result,
    translate,
  };
}

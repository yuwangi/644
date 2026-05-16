import { ref, watch, onMounted } from 'vue';
import { storage } from '../services/storage';

export function useStorage() {
  const config = ref(null);

  const loadConfig = () => {
    config.value = storage.loadConfig();
  };

  const saveConfig = (newConfig) => {
    config.value = newConfig;
    storage.saveConfig(newConfig);
  };

  const updateConfig = (updates) => {
    const updated = { ...config.value, ...updates };
    saveConfig(updated);
  };

  onMounted(() => {
    loadConfig();
  });

  return {
    config,
    loadConfig,
    saveConfig,
    updateConfig,
  };
}

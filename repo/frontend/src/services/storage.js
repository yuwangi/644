import { DEFAULT_CONFIG } from '../utils/constants';

const STORAGE_KEYS = {
  CONFIG: 'translator_config',
  HISTORY: 'translator_history',
};

export const storage = {
  // Config methods
  saveConfig(config) {
    try {
      localStorage.setItem(STORAGE_KEYS.CONFIG, JSON.stringify(config));
      return true;
    } catch (error) {
      console.error('Failed to save config:', error);
      return false;
    }
  },

  loadConfig() {
    try {
      const stored = localStorage.getItem(STORAGE_KEYS.CONFIG);
      if (stored) {
        const parsed = JSON.parse(stored);
        // Merge with defaults to handle new fields
        return {
          ...DEFAULT_CONFIG,
          ...parsed,
          llm: { ...DEFAULT_CONFIG.llm, ...parsed.llm },
        };
      }
    } catch (error) {
      console.error('Failed to load config:', error);
    }
    return DEFAULT_CONFIG;
  },

  // History methods
  saveHistory(item) {
    try {
      const history = this.loadHistory();
      history.unshift({
        ...item,
        timestamp: new Date().toISOString(),
      });
      
      // Keep only last 50 items
      const trimmed = history.slice(0, 50);
      localStorage.setItem(STORAGE_KEYS.HISTORY, JSON.stringify(trimmed));
      return true;
    } catch (error) {
      console.error('Failed to save history:', error);
      return false;
    }
  },

  loadHistory() {
    try {
      const stored = localStorage.getItem(STORAGE_KEYS.HISTORY);
      return stored ? JSON.parse(stored) : [];
    } catch (error) {
      console.error('Failed to load history:', error);
      return [];
    }
  },

  clearHistory() {
    try {
      localStorage.removeItem(STORAGE_KEYS.HISTORY);
      return true;
    } catch (error) {
      console.error('Failed to clear history:', error);
      return false;
    }
  },
};

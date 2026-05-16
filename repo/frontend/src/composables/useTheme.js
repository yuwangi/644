import { ref, watch, onMounted } from 'vue';

export function useTheme() {
  const theme = ref('dark');

  const setTheme = (newTheme) => {
    theme.value = newTheme;
    
    if (newTheme === 'dark') {
      document.documentElement.classList.add('dark');
    } else {
      document.documentElement.classList.remove('dark');
    }
    
    localStorage.setItem('theme', newTheme);
  };

  const toggleTheme = () => {
    setTheme(theme.value === 'dark' ? 'light' : 'dark');
  };

  onMounted(() => {
    const stored = localStorage.getItem('theme');
    if (stored) {
      setTheme(stored);
    } else {
      // Default to dark theme
      setTheme('dark');
    }
  });

  return {
    theme,
    setTheme,
    toggleTheme,
  };
}

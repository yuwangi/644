<template>
  <div class="inline-flex items-center justify-center">
    <div class="animate-spin rounded-full h-5 w-5 border-2 border-white border-t-transparent"></div>
  </div>
</template>

<script setup>
defineProps({
  text: {
    type: String,
    default: '',
  },
});
</script>

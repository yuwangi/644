<template>
  <div class="relative">
    <label v-if="label" class="label">{{ label }}</label>
    <select
      :value="modelValue"
      @change="emit('update:modelValue', $event.target.value)"
      class="select-field"
      :disabled="disabled"
    >
      <option v-for="option in options" :key="option.code" :value="option.code">
        {{ option.name }} ({{ option.nativeName }})
      </option>
    </select>
  </div>
</template>

<script setup>
defineProps({
  modelValue: {
    type: String,
    required: true,
  },
  options: {
    type: Array,
    required: true,
  },
  label: {
    type: String,
    default: '',
  },
  disabled: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(['update:modelValue']);
</script>

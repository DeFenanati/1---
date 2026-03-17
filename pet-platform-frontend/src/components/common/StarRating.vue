<template>
  <div class="star-rating">
    <el-rate
      :model-value="modelValue"
      :disabled="readonly"
      :size="size"
      :colors="ratingColors"
      :void-color="'#e2e8f0'"
      allow-half
      @update:model-value="handleChange"
    />
    <span v-if="showScore && modelValue > 0" class="rating-score">
      {{ modelValue.toFixed(1) }}
    </span>
  </div>
</template>

<script setup>
defineProps({
  modelValue: {
    type: Number,
    default: 0,
  },
  readonly: {
    type: Boolean,
    default: false,
  },
  size: {
    type: String,
    default: 'default',
    validator: (val) => ['small', 'default', 'large'].includes(val),
  },
  showScore: {
    type: Boolean,
    default: true,
  },
})

const emit = defineEmits(['update:modelValue'])

const ratingColors = ['#667eea', '#764ba2', '#764ba2']

const handleChange = (val) => {
  emit('update:modelValue', val)
}
</script>

<style scoped>
.star-rating {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.rating-score {
  font-size: 14px;
  font-weight: 600;
  color: #764ba2;
}

.star-rating :deep(.el-rate__icon) {
  margin-right: 4px;
}
</style>

<template>
  <div
    class="glass-card"
    :class="{ hoverable: hoverable }"
    :style="{ padding: padding }"
  >
    <div v-if="title || $slots.header" class="glass-card-header">
      <slot name="header">
        <h3 class="glass-card-title">{{ title }}</h3>
      </slot>
    </div>
    <div class="glass-card-body">
      <slot></slot>
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    default: '',
  },
  hoverable: {
    type: Boolean,
    default: true,
  },
  padding: {
    type: String,
    default: '20px',
  },
})
</script>

<style scoped>
.glass-card {
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
  transition: all 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  overflow: hidden;
}

.glass-card.hoverable:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(102, 126, 234, 0.15);
  border-color: rgba(102, 126, 234, 0.2);
}

.glass-card-header {
  margin-bottom: 16px;
}

.glass-card-title {
  font-size: 18px;
  font-weight: 600;
  color: #2d3748;
  margin: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.glass-card-body {
  width: 100%;
}
</style>

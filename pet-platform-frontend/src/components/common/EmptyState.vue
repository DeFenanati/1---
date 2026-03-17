<template>
  <div class="empty-state">
    <div class="empty-icon">
      <el-icon :size="64">
        <component :is="iconComponent" />
      </el-icon>
    </div>
    <p class="empty-description">{{ description }}</p>
    <div v-if="$slots.default" class="empty-action">
      <slot></slot>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Box, FolderOpened } from '@element-plus/icons-vue'

const props = defineProps({
  description: {
    type: String,
    default: '暂无数据',
  },
  icon: {
    type: String,
    default: 'inbox',
  },
})

const iconMap = {
  inbox: Box,
  folder: FolderOpened,
}

const iconComponent = computed(() => {
  return iconMap[props.icon] || Box
})
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
}

.empty-icon {
  color: #d1d5db;
  margin-bottom: 16px;
  opacity: 0.6;
}

.empty-description {
  font-size: 15px;
  color: #9ca3af;
  margin: 0 0 20px;
  line-height: 1.6;
}

.empty-action {
  margin-top: 8px;
}
</style>

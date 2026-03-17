<template>
  <div class="search-bar">
    <div class="search-input-wrapper">
      <el-icon class="search-prefix-icon"><Search /></el-icon>
      <input
        type="text"
        class="search-input"
        :placeholder="placeholder"
        :value="modelValue"
        @input="handleInput"
        @keyup.enter="handleSearch"
      />
      <transition name="fade">
        <el-icon
          v-if="modelValue"
          class="search-clear-icon"
          @click="handleClear"
        >
          <CircleClose />
        </el-icon>
      </transition>
    </div>
    <button class="search-btn" @click="handleSearch">
      <el-icon><Search /></el-icon>
      <span>搜索</span>
    </button>
  </div>
</template>

<script setup>
import { Search, CircleClose } from '@element-plus/icons-vue'

const props = defineProps({
  placeholder: {
    type: String,
    default: '搜索你感兴趣的内容...',
  },
  modelValue: {
    type: String,
    default: '',
  },
})

const emit = defineEmits(['update:modelValue', 'search'])

let debounceTimer = null

const handleInput = (e) => {
  const value = e.target.value
  emit('update:modelValue', value)

  // Debounce search
  if (debounceTimer) clearTimeout(debounceTimer)
  debounceTimer = setTimeout(() => {
    emit('search', value)
  }, 300)
}

const handleSearch = () => {
  if (debounceTimer) clearTimeout(debounceTimer)
  emit('search', props.modelValue)
}

const handleClear = () => {
  emit('update:modelValue', '')
  emit('search', '')
}
</script>

<style scoped>
.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
  max-width: 600px;
}

.search-input-wrapper {
  flex: 1;
  position: relative;
  display: flex;
  align-items: center;
}

.search-prefix-icon {
  position: absolute;
  left: 16px;
  font-size: 18px;
  color: #a0aec0;
  z-index: 1;
}

.search-input {
  width: 100%;
  height: 44px;
  padding: 0 40px 0 44px;
  border: 2px solid #e2e8f0;
  border-radius: 22px;
  font-size: 15px;
  color: #2d3748;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  outline: none;
  transition: all 0.3s ease;
}

.search-input::placeholder {
  color: #a0aec0;
}

.search-input:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}

.search-clear-icon {
  position: absolute;
  right: 14px;
  font-size: 16px;
  color: #a0aec0;
  cursor: pointer;
  transition: color 0.3s ease;
}

.search-clear-icon:hover {
  color: #667eea;
}

.search-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  height: 44px;
  padding: 0 24px;
  border: none;
  border-radius: 22px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
}

.search-btn:hover {
  opacity: 0.9;
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.search-btn:active {
  transform: translateY(0);
}

/* Transition */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>

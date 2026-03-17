<template>
  <div class="pet-card" @click="emit('click', pet)">
    <div class="pet-card-inner">
      <!-- Pet Image -->
      <div class="pet-image-wrapper">
        <img
          :src="pet.avatar || defaultAvatar"
          :alt="pet.name"
          class="pet-image"
        />
        <div class="pet-gender" :class="pet.gender">
          <el-icon :size="14">
            <Male v-if="pet.gender === 'male'" />
            <Female v-else />
          </el-icon>
        </div>
      </div>

      <!-- Pet Info -->
      <div class="pet-info">
        <h3 class="pet-name">{{ pet.name }}</h3>
        <p class="pet-breed">
          <span class="species-tag">{{ speciesLabel }}</span>
          {{ pet.breed || '未知品种' }}
        </p>
        <div class="pet-status">
          <el-tag
            :type="healthTagType"
            size="small"
            effect="light"
            round
          >
            {{ pet.healthStatus || '健康' }}
          </el-tag>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Male, Female } from '@element-plus/icons-vue'

const props = defineProps({
  pet: {
    type: Object,
    required: true,
    default: () => ({
      id: 0,
      name: '',
      species: '',
      breed: '',
      avatar: '',
      gender: 'male',
      healthStatus: '健康',
    }),
  },
})

const emit = defineEmits(['click'])

const defaultAvatar = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIyMDAiIGhlaWdodD0iMjAwIj48cmVjdCB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgZmlsbD0iI2YwZjBmMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBkb21pbmFudC1iYXNlbGluZT0ibWlkZGxlIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjYzBjMGMwIiBmb250LXNpemU9IjQwIj7wn5BOPC90ZXh0Pjwvc3ZnPg=='

const speciesLabel = computed(() => {
  const map = { dog: '犬', cat: '猫', bird: '鸟', fish: '鱼', other: '其他' }
  return map[props.pet.species] || props.pet.species || '宠物'
})

const healthTagType = computed(() => {
  const status = props.pet.healthStatus
  if (status === '健康' || status === 'healthy') return 'success'
  if (status === '生病' || status === 'sick') return 'danger'
  if (status === '康复中' || status === 'recovering') return 'warning'
  return 'info'
})
</script>

<style scoped>
.pet-card {
  cursor: pointer;
}

.pet-card-inner {
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.pet-card-inner:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(102, 126, 234, 0.15);
  border-color: rgba(102, 126, 234, 0.2);
}

/* Image */
.pet-image-wrapper {
  position: relative;
  width: 100%;
  padding-top: 100%;
  overflow: hidden;
}

.pet-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.pet-card-inner:hover .pet-image {
  transform: scale(1.05);
}

.pet-gender {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  backdrop-filter: blur(8px);
}

.pet-gender.male {
  background: rgba(64, 158, 255, 0.85);
}

.pet-gender.female {
  background: rgba(245, 108, 108, 0.85);
}

/* Info */
.pet-info {
  padding: 16px;
}

.pet-name {
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
  margin: 0 0 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pet-breed {
  font-size: 13px;
  color: #718096;
  margin: 0 0 10px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.species-tag {
  display: inline-block;
  padding: 1px 8px;
  font-size: 11px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 10px;
  font-weight: 500;
}

.pet-status {
  display: flex;
  align-items: center;
}
</style>

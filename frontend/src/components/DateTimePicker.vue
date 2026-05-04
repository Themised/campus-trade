<template>
  <div class="datetime-picker-simple">
    <div class="picker-row">
      <div class="picker-group">
        <label class="picker-label">年份</label>
        <select v-model="year" class="picker-select" @change="updateValue">
          <option v-for="y in years" :key="y" :value="y">{{ y }}年</option>
        </select>
      </div>

      <div class="picker-group">
        <label class="picker-label">月份</label>
        <select v-model="month" class="picker-select" @change="updateValue">
          <option v-for="m in 12" :key="m" :value="m">{{ m }}月</option>
        </select>
      </div>

      <div class="picker-group">
        <label class="picker-label">日期</label>
        <select v-model="day" class="picker-select" @change="updateValue">
          <option v-for="d in daysInMonth" :key="d" :value="d">{{ d }}日</option>
        </select>
      </div>
    </div>

    <div class="picker-row">
      <div class="picker-group">
        <label class="picker-label">小时</label>
        <select v-model="hour" class="picker-select" @change="updateValue">
          <option v-for="h in 24" :key="h-1" :value="h-1">{{ String(h-1).padStart(2, '0') }}时</option>
        </select>
      </div>

      <div class="picker-group">
        <label class="picker-label">分钟</label>
        <select v-model="minute" class="picker-select" @change="updateValue">
          <option v-for="m in [0, 15, 30, 45]" :key="m" :value="m">{{ String(m).padStart(2, '0') }}分</option>
        </select>
      </div>
    </div>

    <div class="result-preview">
      <span class="preview-icon">📅</span>
      <span class="preview-text">{{ previewText }}</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

const year = ref(new Date().getFullYear())
const month = ref(new Date().getMonth() + 1)
const day = ref(new Date().getDate())
const hour = ref(14)
const minute = ref(0)

// 生成年份列表（当前年份到未来2年）
const years = computed(() => {
  const currentYear = new Date().getFullYear()
  return [currentYear, currentYear + 1, currentYear + 2]
})

// 计算当月天数
const daysInMonth = computed(() => {
  return new Date(year.value, month.value, 0).getDate()
})

// 预览文本
const previewText = computed(() => {
  const weekdays = ['日', '一', '二', '三', '四', '五', '六']
  const date = new Date(year.value, month.value - 1, day.value)
  const weekday = weekdays[date.getDay()]

  return `${year.value}年${month.value}月${day.value}日 星期${weekday} ${String(hour.value).padStart(2, '0')}:${String(minute.value).padStart(2, '0')}`
})

// 更新值
const updateValue = () => {
  // 检查日期是否有效
  if (day.value > daysInMonth.value) {
    day.value = daysInMonth.value
  }

  const dateStr = `${year.value}-${String(month.value).padStart(2, '0')}-${String(day.value).padStart(2, '0')}`
  const timeStr = `${String(hour.value).padStart(2, '0')}:${String(minute.value).padStart(2, '0')}:00`

  emit('update:modelValue', `${dateStr} ${timeStr}`)
}

// 监听外部值变化
watch(() => props.modelValue, (val) => {
  if (val) {
    const [datePart, timePart] = val.split(' ')
    if (datePart) {
      const [y, m, d] = datePart.split('-')
      year.value = parseInt(y)
      month.value = parseInt(m)
      day.value = parseInt(d)
    }
    if (timePart) {
      const [h, min] = timePart.split(':')
      hour.value = parseInt(h)
      minute.value = parseInt(min)
    }
  }
}, { immediate: true })

// 初始化时发送默认值
onMounted(() => {
  updateValue()
})
</script>

<style scoped>
.datetime-picker-simple {
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #fff5f0 0%, #ffe8e0 100%);
  border-radius: 12px;
  border: 2px solid #ffe8e0;
}

.picker-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.picker-group {
  flex: 1;
  min-width: 100px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.picker-label {
  font-size: 13px;
  font-weight: 600;
  color: #666;
}

.picker-select {
  padding: 10px 12px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  background: white;
  font-size: 15px;
  font-weight: 500;
  color: #1a1a2e;
  cursor: pointer;
  transition: all 0.3s ease;
  outline: none;
}

.picker-select:hover {
  border-color: #FF6B35;
}

.picker-select:focus {
  border-color: #FF6B35;
  box-shadow: 0 0 0 3px rgba(255, 107, 53, 0.1);
}

.result-preview {
  background: white;
  border: 2px solid #FF6B35;
  border-radius: 10px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 8px;
}

.preview-icon {
  font-size: 24px;
}

.preview-text {
  font-size: 16px;
  font-weight: 600;
  color: #FF6B35;
  flex: 1;
}

@media (max-width: 640px) {
  .picker-row {
    flex-direction: column;
  }

  .picker-group {
    min-width: 100%;
  }
}
</style>

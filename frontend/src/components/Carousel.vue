<template>
  <div class="carousel-wrapper" @mouseenter="pauseAutoplay" @mouseleave="resumeAutoplay">
    <div class="carousel-container">
      <div class="carousel-track" :style="trackTransform">
        <div
          v-for="(slide, index) in extendedSlides"
          :key="`slide-${index}`"
          class="carousel-item"
          :class="{
            'is-active': isActiveSlide(index)
          }"
          @click="handleSlideClick(index)"
        >
          <div class="item-inner">
            <img
              :src="slide.image || 'https://via.placeholder.com/500x280/FF6B35/FFFFFF?text=校园闲置'"
              :alt="slide.title"
              @error="handleImageError"
            />
            <div class="item-content" v-show="isActiveSlide(index)">
              <h3 class="item-title">{{ slide.title }}</h3>
              <p class="item-desc">{{ slide.description }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Navigation -->
    <button class="nav-btn prev" @click="prev" aria-label="上一张">
      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
        <polyline points="15 18 9 12 15 6"></polyline>
      </svg>
    </button>
    <button class="nav-btn next" @click="next" aria-label="下一张">
      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
        <polyline points="9 18 15 12 9 6"></polyline>
      </svg>
    </button>

    <!-- Indicators -->
    <div class="indicators">
      <button
        v-for="(slide, index) in slides"
        :key="`dot-${index}`"
        class="indicator"
        :class="{ active: index === currentIndex }"
        @click="goTo(index)"
      ></button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'

const props = defineProps({
  slides: {
    type: Array,
    required: true,
    default: () => []
  },
  autoplayInterval: {
    type: Number,
    default: 3000
  }
})

const currentIndex = ref(0)
const isPaused = ref(false)
const isTransitioning = ref(false)
let autoplayTimer = null

const extendedSlides = computed(() => {
  if (props.slides.length === 0) return []
  if (props.slides.length === 1) return [...props.slides, ...props.slides, ...props.slides]
  // 在前后各添加两张，确保左右都能看到
  return [
    props.slides[props.slides.length - 2],
    props.slides[props.slides.length - 1],
    ...props.slides,
    props.slides[0],
    props.slides[1]
  ]
})

const trackTransform = computed(() => {
  const slideWidth = 500 // 每张卡片宽度
  const gap = 8 // 卡片间距
  // 因为前面添加了2张，所以实际索引需要+2
  // 但是视觉中间是+1的位置
  const centerIndex = currentIndex.value + 2
  const offset = centerIndex * (slideWidth + gap)
  // 让中间的卡片居中显示
  return {
    transform: `translateX(calc(50% - ${offset}px + ${slideWidth / 2}px))`,
    transition: isTransitioning.value ? 'transform 0.65s cubic-bezier(0.22, 1, 0.36, 1)' : 'none'
  }
})

const isActiveSlide = (index) => {
  // 中间显示的卡片索引
  return index === currentIndex.value + 1
}

const isPrevSlide = (index) => {
  return index === currentIndex.value
}

const isNextSlide = (index) => {
  return index === currentIndex.value + 2
}

const next = () => {
  if (isTransitioning.value) return
  isTransitioning.value = true
  currentIndex.value++

  setTimeout(() => {
    if (currentIndex.value >= props.slides.length) {
      isTransitioning.value = false
      currentIndex.value = 0
    } else {
      isTransitioning.value = false
    }
  }, 650)
}

const prev = () => {
  if (isTransitioning.value) return
  isTransitioning.value = true
  currentIndex.value--

  setTimeout(() => {
    if (currentIndex.value < 0) {
      isTransitioning.value = false
      currentIndex.value = props.slides.length - 1
    } else {
      isTransitioning.value = false
    }
  }, 650)
}

const goTo = (index) => {
  if (isTransitioning.value || index === currentIndex.value) return
  isTransitioning.value = true
  currentIndex.value = index
  setTimeout(() => {
    isTransitioning.value = false
  }, 650)
}

const handleSlideClick = (index) => {
  const actualIndex = index - 2
  if (actualIndex >= 0 && actualIndex < props.slides.length && actualIndex !== currentIndex.value) {
    goTo(actualIndex)
  }
}

const handleImageError = (e) => {
  e.target.src = 'https://via.placeholder.com/500x280/FF6B35/FFFFFF?text=校园闲置'
}

const startAutoplay = () => {
  if (props.slides.length <= 1) return
  autoplayTimer = setInterval(() => {
    if (!isPaused.value) {
      next()
    }
  }, props.autoplayInterval)
}

const stopAutoplay = () => {
  if (autoplayTimer) {
    clearInterval(autoplayTimer)
    autoplayTimer = null
  }
}

const pauseAutoplay = () => {
  isPaused.value = true
}

const resumeAutoplay = () => {
  isPaused.value = false
}

onMounted(() => {
  startAutoplay()
})

onUnmounted(() => {
  stopAutoplay()
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@500;600;700&display=swap');

.carousel-wrapper {
  position: relative;
  width: 100%;
  height: 320px;
  overflow: hidden;
  background: transparent;
  padding: 0 80px;
}

.carousel-container {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.carousel-track {
  display: flex;
  align-items: center;
  height: 100%;
  gap: 8px;
  will-change: transform;
}

.carousel-item {
  flex-shrink: 0;
  width: 500px;
  height: 280px;
  cursor: pointer;
  transition: all 0.65s cubic-bezier(0.22, 1, 0.36, 1);
  opacity: 0.6;
  transform: scale(0.85);
  filter: brightness(0.8);
}

.carousel-item.is-active {
  opacity: 1;
  transform: scale(1.08);
  filter: brightness(1);
  z-index: 3;
}

.carousel-item.is-prev,
.carousel-item.is-next {
  opacity: 0.7;
  transform: scale(0.9);
  filter: brightness(0.85);
  z-index: 2;
}

.item-inner {
  position: relative;
  width: 100%;
  height: 100%;
  border-radius: 20px;
  overflow: hidden;
  background: #fff;
  box-shadow:
    0 4px 12px rgba(0, 0, 0, 0.08),
    0 1px 3px rgba(0, 0, 0, 0.05);
  transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.carousel-item.is-active .item-inner {
  box-shadow:
    0 24px 80px rgba(255, 107, 53, 0.25),
    0 12px 32px rgba(0, 0, 0, 0.15);
  border: 2px solid rgba(255, 107, 53, 0.2);
}

.item-inner:hover {
  transform: translateY(-4px);
}

.item-inner img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  user-select: none;
}

.item-content {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 24px;
  background: linear-gradient(
    to top,
    rgba(0, 0, 0, 0.5) 0%,
    rgba(0, 0, 0, 0.3) 50%,
    transparent 100%
  );
  transition: opacity 0.4s ease;
}

.item-title {
  font-family: 'Plus Jakarta Sans', sans-serif;
  font-size: 22px;
  font-weight: 700;
  color: #ffffff;
  margin: 0 0 6px 0;
  text-shadow: 0 2px 12px rgba(0, 0, 0, 0.5);
  letter-spacing: -0.3px;
  line-height: 1.3;
}

.item-desc {
  font-family: 'Plus Jakarta Sans', sans-serif;
  font-size: 14px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.92);
  margin: 0;
  text-shadow: 0 1px 6px rgba(0, 0, 0, 0.4);
  line-height: 1.5;
}

/* Navigation */
.nav-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 44px;
  height: 44px;
  border-radius: 50%;
  border: none;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(12px);
  color: #2a2a2a;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
  z-index: 10;
}

.carousel-wrapper:hover .nav-btn {
  opacity: 1;
}

.nav-btn.prev {
  left: 20px;
}

.nav-btn.next {
  right: 20px;
}

.nav-btn:hover {
  background: #FF6B35;
  color: #ffffff;
  transform: translateY(-50%) scale(1.1);
  box-shadow: 0 6px 28px rgba(255, 107, 53, 0.4);
}

.nav-btn:active {
  transform: translateY(-50%) scale(0.95);
}

/* Indicators */
.indicators {
  position: absolute;
  bottom: 12px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 6px;
  padding: 3px 8px;
  background: rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(8px);
  border-radius: 12px;
  z-index: 10;
}

.indicator {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  border: none;
  background: rgba(255, 255, 255, 0.35);
  cursor: pointer;
  padding: 0;
  transition: all 0.3s ease;
}

.indicator:hover {
  background: rgba(255, 255, 255, 0.6);
  transform: scale(1.2);
}

.indicator.active {
  width: 16px;
  border-radius: 2.5px;
  background: rgba(255, 255, 255, 0.75);
}

/* Responsive */
@media (max-width: 768px) {
  .carousel-wrapper {
    height: 240px;
    padding: 0 40px;
  }

  .carousel-item {
    width: 340px;
    height: 200px;
  }

  .item-inner {
    border-radius: 16px;
  }

  .item-content {
    padding: 18px;
  }

  .item-title {
    font-size: 18px;
  }

  .item-desc {
    font-size: 13px;
  }

  .nav-btn {
    width: 38px;
    height: 38px;
  }

  .nav-btn.prev {
    left: 12px;
  }

  .nav-btn.next {
    right: 12px;
  }

  .indicators {
    bottom: 16px;
    padding: 5px 10px;
    gap: 6px;
  }

  .indicator {
    width: 5px;
    height: 5px;
  }

  .indicator.active {
    width: 18px;
  }
}
</style>

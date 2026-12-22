<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { profile } from '../composables/useProfile'

const emit = defineEmits<{
  reveal: []
  done: []
}>()

const year = new Date().getFullYear()
const progress = ref(0)
const leaving = ref(false)
const progressLabel = computed(() => String(progress.value).padStart(3, '0'))

const DURATION = 1050
const EXIT_DURATION = 700
let frame = 0
let startTime = 0
let exitTimer: number | undefined

function beginExit() {
  if (leaving.value) return
  leaving.value = true
  emit('reveal')
  exitTimer = window.setTimeout(() => emit('done'), EXIT_DURATION)
}

function skip() {
  if (leaving.value) return
  cancelAnimationFrame(frame)
  progress.value = 100
  beginExit()
}

function tick(now: number) {
  if (!startTime) startTime = now
  const ratio = Math.min(1, (now - startTime) / DURATION)
  const eased = 1 - Math.pow(1 - ratio, 3)
  progress.value = Math.round(eased * 100)

  if (ratio < 1) {
    frame = requestAnimationFrame(tick)
  } else {
    beginExit()
  }
}

function onKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape' || event.key === 'Enter' || event.key === ' ') {
    skip()
  }
}

onMounted(() => {
  frame = requestAnimationFrame(tick)
  window.addEventListener('keydown', onKeydown)
})

onBeforeUnmount(() => {
  cancelAnimationFrame(frame)
  if (exitTimer) window.clearTimeout(exitTimer)
  window.removeEventListener('keydown', onKeydown)
})
</script>

<template>
  <div class="intro-overlay" :class="{ 'is-leaving': leaving }" aria-hidden="true" @click="skip">
    <div class="intro-grid" />
    <div class="intro-glow" />
    <span class="intro-corner top-left">MYSELF / PORTFOLIO</span>
    <span class="intro-corner top-right">EST. {{ year }}</span>

    <div class="intro-content">
      <p class="intro-eyebrow">WELCOME TO MY WORLD</p>
      <h1 class="intro-title">{{ profile.name }}</h1>
      <p class="intro-role">
        <span>{{ profile.role }}</span>
        <span v-if="profile.focus" class="intro-role-dot" aria-hidden="true" />
        <span v-if="profile.focus" class="intro-role-focus">{{ profile.focus }}</span>
      </p>
      <div class="intro-bar">
        <span class="intro-bar-fill" :style="{ transform: `scaleX(${progress / 100})` }" />
      </div>
      <div class="intro-meta">
        <span>LOADING EXPERIENCE</span>
        <span>{{ progressLabel }}%</span>
      </div>
    </div>

    <span class="intro-skip">点击任意处跳过</span>
  </div>
</template>

<style scoped>
.intro-overlay {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: #04060d;
  cursor: pointer;
  transition: transform 0.7s cubic-bezier(0.76, 0, 0.24, 1);
  will-change: transform;
}

.intro-overlay::after {
  content: '';
  position: absolute;
  right: 0;
  bottom: 0;
  left: 0;
  height: 2px;
  background: linear-gradient(90deg, transparent, #22d3ee 35%, #818cf8 65%, transparent);
  box-shadow: 0 0 24px rgba(34, 211, 238, 0.8);
  opacity: 0.85;
}

.intro-overlay.is-leaving {
  transform: translateY(-100%);
}

.intro-grid {
  position: absolute;
  inset: 0;
  background-image: linear-gradient(rgba(148, 163, 184, 0.07) 1px, transparent 1px),
    linear-gradient(90deg, rgba(148, 163, 184, 0.07) 1px, transparent 1px);
  background-size: 72px 72px;
  -webkit-mask-image: radial-gradient(ellipse 60% 60% at 50% 50%, #000 20%, transparent 75%);
  mask-image: radial-gradient(ellipse 60% 60% at 50% 50%, #000 20%, transparent 75%);
}

.intro-glow {
  position: absolute;
  width: 460px;
  height: 460px;
  border-radius: 9999px;
  background: radial-gradient(circle, rgba(34, 211, 238, 0.22), rgba(129, 140, 248, 0.12) 45%, transparent 70%);
  filter: blur(60px);
  animation: introGlow 3s ease-in-out infinite;
}

.intro-content {
  position: relative;
  z-index: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-inline: 1.5rem;
  text-align: center;
  transition: opacity 0.35s ease, transform 0.45s ease;
}

.intro-overlay.is-leaving .intro-content {
  opacity: 0;
  transform: translateY(-22px) scale(0.98);
}

.intro-eyebrow {
  margin: 0 0 1.1rem;
  font-family: var(--font-mono);
  font-size: 0.68rem;
  letter-spacing: 0.38em;
  color: #64748b;
  animation: introFade 0.6s ease both;
}

.intro-title {
  margin: 0;
  max-width: 90vw;
  padding-left: 0.08em;
  font-size: clamp(3.2rem, 10vw, 7rem);
  font-weight: 800;
  line-height: 1.06;
  letter-spacing: 0.08em;
  text-align: center;
  background: linear-gradient(135deg, #f8fafc 8%, #67e8f9 50%, #818cf8 94%);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  overflow-wrap: anywhere;
  animation: introMark 0.95s cubic-bezier(0.22, 1, 0.36, 1) both;
}

.intro-role {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: center;
  gap: 0.65rem;
  margin: 1rem 0 0;
  padding-left: 0.08em;
  font-size: clamp(0.78rem, 1.8vw, 0.92rem);
  letter-spacing: 0.16em;
  color: #cbd5e1;
  animation: introFade 0.7s 0.22s ease both;
}

.intro-role-dot {
  width: 0.28rem;
  height: 0.28rem;
  border-radius: 9999px;
  background: #22d3ee;
  box-shadow: 0 0 10px rgba(34, 211, 238, 0.9);
}

.intro-role-focus {
  color: #67e8f9;
}

.intro-bar {
  position: relative;
  width: min(280px, 62vw);
  height: 1px;
  margin-top: 1.4rem;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.12);
}

.intro-bar-fill {
  position: absolute;
  inset: 0;
  transform-origin: left center;
  background: linear-gradient(90deg, #22d3ee, #818cf8);
  box-shadow: 0 0 12px rgba(34, 211, 238, 0.8);
  transition: transform 0.08s linear;
}

.intro-meta {
  display: flex;
  justify-content: space-between;
  width: min(280px, 62vw);
  margin-top: 0.7rem;
  font-family: var(--font-mono);
  font-size: 0.62rem;
  letter-spacing: 0.16em;
  color: #475569;
  animation: introFade 0.7s 0.35s ease both;
}

.intro-corner {
  position: absolute;
  font-family: var(--font-mono);
  font-size: 0.6rem;
  letter-spacing: 0.25em;
  color: #334155;
  animation: introFade 0.7s 0.4s ease both;
}

.top-left {
  top: 1.75rem;
  left: 2rem;
}

.top-right {
  top: 1.75rem;
  right: 2rem;
}

.intro-skip {
  position: absolute;
  bottom: 1.75rem;
  left: 50%;
  transform: translateX(-50%);
  font-size: 0.68rem;
  letter-spacing: 0.18em;
  white-space: nowrap;
  color: #475569;
  animation: introFade 0.7s 0.8s ease both;
}

@keyframes introGlow {
  0%,
  100% {
    transform: scale(0.92);
    opacity: 0.7;
  }
  50% {
    transform: scale(1.08);
    opacity: 1;
  }
}

@keyframes introFade {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes introMark {
  from {
    opacity: 0;
    transform: translateY(24px) scale(0.94);
    filter: blur(12px);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
    filter: blur(0);
  }
}
</style>
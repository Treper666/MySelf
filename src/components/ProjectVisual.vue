<script setup lang="ts">
import type { Tone } from '../data/profile'

defineProps<{
  index: string
  title: string
  tone: Tone
  compact?: boolean
}>()
</script>

<template>
  <div class="project-visual" :class="[`tone-${tone}`, { 'is-compact': compact }]">
    <div class="visual-window">
      <span class="window-dot" />
      <span class="window-dot" />
      <span class="window-dot" />
    </div>
    <span class="visual-index">{{ index }}</span>
    <div class="visual-lines">
      <span style="width: 58%" />
      <span style="width: 82%" />
      <span style="width: 44%" />
      <span style="width: 68%" />
    </div>
    <span class="visual-label">{{ title }}</span>
  </div>
</template>

<style scoped>
.project-visual {
  position: relative;
  display: flex;
  min-height: 230px;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.07);
  border-radius: 0.95rem;
  background-color: #070b16;
}

.project-visual.is-compact {
  min-height: 190px;
  border: none;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 0;
}

.tone-cyan {
  background-image: radial-gradient(120% 120% at 85% 15%, rgba(34, 211, 238, 0.28), transparent 55%),
    linear-gradient(135deg, #0a1626, #070b16 65%);
}

.tone-violet {
  background-image: radial-gradient(120% 120% at 85% 15%, rgba(129, 140, 248, 0.3), transparent 55%),
    linear-gradient(135deg, #11132a, #070b16 65%);
}

.tone-emerald {
  background-image: radial-gradient(120% 120% at 85% 15%, rgba(52, 211, 153, 0.25), transparent 55%),
    linear-gradient(135deg, #081a18, #070b16 65%);
}

.visual-window {
  position: absolute;
  top: 1rem;
  left: 1rem;
  z-index: 2;
  display: flex;
  gap: 0.35rem;
}

.window-dot {
  width: 0.45rem;
  height: 0.45rem;
  border-radius: 9999px;
  background: rgba(255, 255, 255, 0.22);
}

.visual-index {
  position: absolute;
  right: 0.75rem;
  bottom: -0.5rem;
  font-family: var(--font-mono);
  font-size: 7.5rem;
  font-weight: 800;
  line-height: 1;
  letter-spacing: -0.08em;
  color: rgba(255, 255, 255, 0.07);
  user-select: none;
  transition: transform 0.5s cubic-bezier(0.22, 1, 0.36, 1), color 0.5s ease;
}

.visual-lines {
  position: absolute;
  top: 50%;
  left: 1.4rem;
  display: flex;
  width: 46%;
  flex-direction: column;
  gap: 0.55rem;
  transform: translateY(-50%);
}

.visual-lines span {
  display: block;
  height: 0.38rem;
  border-radius: 9999px;
  background: linear-gradient(90deg, rgba(255, 255, 255, 0.24), rgba(255, 255, 255, 0.05));
  transform-origin: left center;
  transition: transform 0.45s cubic-bezier(0.22, 1, 0.36, 1);
}

.visual-label {
  position: absolute;
  bottom: 1.1rem;
  left: 1.4rem;
  z-index: 2;
  font-family: var(--font-mono);
  font-size: 0.66rem;
  letter-spacing: 0.16em;
  color: rgba(226, 232, 240, 0.45);
}

.project-visual:hover .visual-index {
  color: rgba(255, 255, 255, 0.12);
  transform: translateY(-6px);
}

.project-visual:hover .visual-lines span:nth-child(2) {
  transform: scaleX(1.1);
}

.project-visual:hover .visual-lines span:nth-child(4) {
  transform: scaleX(1.08);
}
</style>
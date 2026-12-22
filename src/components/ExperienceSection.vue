<script setup lang="ts">
import { Calendar } from '@lucide/vue'
import { profile } from '../composables/useProfile'
import SectionHeading from './SectionHeading.vue'
</script>

<template>
  <section id="experience" class="section relative border-y border-white/5 bg-white/[0.015]">
    <div class="container-page">
      <SectionHeading
        v-reveal
        index="04"
        eyebrow="JOURNEY"
        title="经历与成长"
        description="每一段经历都让我离「把事做好」更近一步。"
      />

      <div class="relative mx-auto max-w-3xl">
        <div class="timeline-line" aria-hidden="true" />
        <div class="space-y-7">
          <article
            v-for="(item, index) in profile.timeline"
            :key="item.period + item.title"
            v-reveal="index * 100"
            class="timeline-item relative"
          >
            <span class="timeline-dot" aria-hidden="true" />
            <div class="glass-card p-6 md:p-7">
              <span class="period-pill">
                <Calendar :size="13" />
                {{ item.period }}
              </span>
              <h3 class="mt-4 text-lg font-semibold text-slate-100 md:text-xl">{{ item.title }}</h3>
              <p class="mt-1 text-sm text-cyan-300/80">{{ item.org }}</p>
              <p class="mt-3 text-sm leading-7 text-slate-400">{{ item.description }}</p>
              <div class="mt-4 flex flex-wrap gap-2">
                <span v-for="tag in item.tags" :key="tag" class="tag">{{ tag }}</span>
              </div>
            </div>
          </article>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.timeline-line {
  position: absolute;
  top: 0.5rem;
  bottom: 0.5rem;
  left: 1.125rem;
  width: 1px;
  background: linear-gradient(180deg, rgba(34, 211, 238, 0.65), rgba(129, 140, 248, 0.35) 55%, transparent);
}

.timeline-item {
  padding-left: 2.5rem;
}

.timeline-dot {
  position: absolute;
  top: 1.85rem;
  left: 0.75rem;
  width: 0.75rem;
  height: 0.75rem;
  border: 2px solid #22d3ee;
  border-radius: 9999px;
  background: #05070f;
  box-shadow: 0 0 0 4px rgba(34, 211, 238, 0.12), 0 0 18px rgba(34, 211, 238, 0.55);
}

.timeline-dot::after {
  content: '';
  position: absolute;
  inset: -5px;
  border: 1px solid rgba(34, 211, 238, 0.35);
  border-radius: 9999px;
  animation: dotPulse 2.6s ease-out infinite;
}

.period-pill {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  border: 1px solid rgba(34, 211, 238, 0.25);
  border-radius: 9999px;
  padding: 0.3rem 0.75rem;
  background: rgba(34, 211, 238, 0.08);
  font-family: var(--font-mono);
  font-size: 0.72rem;
  color: #a5f3fc;
}

@keyframes dotPulse {
  0% {
    opacity: 0.8;
    transform: scale(0.7);
  }
  70%,
  100% {
    opacity: 0;
    transform: scale(1.5);
  }
}
</style>
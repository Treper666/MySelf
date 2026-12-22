<script setup lang="ts">
import type { Component } from 'vue'
import { Activity, Briefcase, Mail, MapPin, Sparkles, Target, Zap } from '@lucide/vue'
import { profile } from '../composables/useProfile'
import SectionHeading from './SectionHeading.vue'

const highlightIcons: Component[] = [Sparkles, Target, Zap]
const factIcons: Component[] = [MapPin, Briefcase, Activity, Mail]
</script>

<template>
  <section id="about" class="section relative">
    <div class="container-page">
      <SectionHeading
        v-reveal
        index="01"
        eyebrow="ABOUT"
        title="关于我"
        description="不只是写代码，更关注技术如何创造真实价值。"
      />

      <div class="grid gap-10 lg:grid-cols-[1.25fr_0.75fr] lg:gap-14">
        <div v-reveal>
          <div class="space-y-5 text-base leading-8 text-slate-300 md:text-[17px]">
            <p v-for="(paragraph, index) in profile.about.paragraphs" :key="index">
              {{ paragraph }}
            </p>
          </div>

          <div class="mt-10 grid gap-4 sm:grid-cols-3">
            <div
              v-for="(highlight, index) in profile.about.highlights"
              :key="`${highlight.title}-${index}`"
              v-reveal="index * 90"
            >
              <div class="glass-card h-full p-5">
                <div class="mb-3 flex h-9 w-9 items-center justify-center rounded-lg bg-cyan-400/10 text-cyan-300">
                  <component :is="highlightIcons[index % highlightIcons.length]" :size="18" />
                </div>
                <h3 class="text-sm font-semibold text-slate-100">{{ highlight.title }}</h3>
                <p class="mt-2 text-sm leading-6 text-slate-400">{{ highlight.description }}</p>
              </div>
            </div>
          </div>
        </div>

        <aside v-reveal="140" class="profile-panel">
          <div class="flex items-center gap-4">
            <div class="avatar-mark">
              <img v-if="profile.avatarUrl" :src="profile.avatarUrl" :alt="profile.name" />
              <template v-else>{{ profile.initials }}</template>
            </div>
            <div>
              <p class="text-lg font-semibold text-slate-100">{{ profile.name }}</p>
              <p class="mt-0.5 text-sm text-slate-400">{{ profile.role }}</p>
            </div>
          </div>

          <div class="mt-6 h-px bg-gradient-to-r from-white/15 to-transparent" />

          <dl class="mt-6 space-y-4">
            <div
              v-for="(fact, index) in profile.about.facts"
              :key="`${fact.label}-${index}`"
              class="flex items-start gap-3"
            >
              <component :is="factIcons[index % factIcons.length]" :size="16" class="mt-0.5 shrink-0 text-cyan-300/80" />
              <div>
                <dt class="text-xs text-slate-500">{{ fact.label }}</dt>
                <dd class="mt-0.5 text-sm text-slate-200">{{ fact.value }}</dd>
              </div>
            </div>
          </dl>

          <div class="mt-7 rounded-xl border border-cyan-400/20 bg-cyan-400/5 p-4">
            <p class="font-mono text-xs leading-6 text-cyan-200/80">"把复杂留给架构，把简单交给用户。"</p>
          </div>
        </aside>
      </div>
    </div>
  </section>
</template>

<style scoped>
.profile-panel {
  position: relative;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 1.25rem;
  padding: 1.75rem;
  background: linear-gradient(180deg, rgba(13, 20, 38, 0.9), rgba(8, 12, 24, 0.85));
  box-shadow: 0 24px 60px -30px rgba(34, 211, 238, 0.35);
}

.profile-panel::before {
  content: '';
  position: absolute;
  top: -80px;
  right: -60px;
  width: 200px;
  height: 200px;
  border-radius: 9999px;
  background: radial-gradient(circle, rgba(34, 211, 238, 0.18), transparent 70%);
  filter: blur(10px);
  pointer-events: none;
}

.avatar-mark {
  display: flex;
  width: 4rem;
  height: 4rem;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border: 1px solid rgba(34, 211, 238, 0.35);
  border-radius: 1rem;
  background: linear-gradient(135deg, rgba(34, 211, 238, 0.2), rgba(129, 140, 248, 0.24));
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.1);
  font-family: var(--font-mono);
  font-size: 1.1rem;
  font-weight: 700;
  letter-spacing: 0.05em;
  color: #a5f3fc;
}

.avatar-mark img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
</style>
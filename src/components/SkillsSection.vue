<script setup lang="ts">
import type { Component } from 'vue'
import { Database, LayoutTemplate, Server, Wrench } from '@lucide/vue'
import { profile } from '../composables/useProfile'
import type { SkillIcon } from '../data/profile'
import SectionHeading from './SectionHeading.vue'

const skillIcons: Record<SkillIcon, Component> = {
  server: Server,
  layout: LayoutTemplate,
  database: Database,
  tools: Wrench,
}
</script>

<template>
  <section id="skills" class="section relative overflow-hidden border-y border-white/5 bg-white/[0.015]">
    <div class="container-page">
      <SectionHeading
        v-reveal
        index="02"
        eyebrow="SKILLS"
        title="专业技能"
        description="持续构建完整的技术栈，在工程实践中保持学习与精进。"
      />

      <div class="grid gap-5 md:grid-cols-2">
        <article
          v-for="(group, index) in profile.skills"
          :key="group.title"
          v-reveal="index * 90"
          class="skill-card"
        >
          <div class="flex items-start justify-between gap-4">
            <div class="skill-icon">
              <component :is="skillIcons[group.icon]" :size="22" />
            </div>
            <span class="font-mono text-xs text-slate-600">0{{ index + 1 }}</span>
          </div>

          <h3 class="mt-5 text-lg font-semibold text-slate-100">{{ group.title }}</h3>
          <p class="mt-2 text-sm leading-6 text-slate-400">{{ group.description }}</p>

          <div class="mt-5 flex flex-wrap gap-2">
            <span v-for="item in group.items" :key="item" class="tag">{{ item }}</span>
          </div>
        </article>
      </div>
    </div>
  </section>
</template>

<style scoped>
.skill-card {
  position: relative;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 1.1rem;
  padding: 1.6rem;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.7), rgba(8, 12, 24, 0.82));
  transition: transform 0.3s ease, border-color 0.3s ease, box-shadow 0.3s ease;
}

.skill-card::after {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  left: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(34, 211, 238, 0.6), transparent);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.skill-card:hover {
  border-color: rgba(34, 211, 238, 0.32);
  box-shadow: 0 24px 60px -34px rgba(34, 211, 238, 0.5);
  transform: translateY(-4px);
}

.skill-card:hover::after {
  opacity: 1;
}

.skill-icon {
  display: flex;
  width: 3rem;
  height: 3rem;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(34, 211, 238, 0.22);
  border-radius: 0.85rem;
  background: linear-gradient(135deg, rgba(34, 211, 238, 0.14), rgba(129, 140, 248, 0.14));
  color: #67e8f9;
}
</style>
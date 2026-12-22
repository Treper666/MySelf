<script setup lang="ts">
import { computed } from 'vue'
import { ArrowUpRight, CircleCheck } from '@lucide/vue'
import GithubIcon from './GithubIcon.vue'
import { profile } from '../composables/useProfile'
import ProjectVisual from './ProjectVisual.vue'
import SectionHeading from './SectionHeading.vue'

const featuredProject = computed(
  () => profile.projects.find((project) => project.featured) ?? profile.projects[0],
)
const otherProjects = computed(() => profile.projects.filter((project) => !project.featured))
</script>

<template>
  <section id="projects" class="section relative">
    <div class="container-page">
      <SectionHeading
        v-reveal
        index="03"
        eyebrow="SELECTED WORK"
        title="项目作品"
        description="以下是我的部分代表项目，展示我在实际场景中的思考与落地能力。"
      />

      <div class="space-y-6">
        <article v-if="featuredProject" v-reveal class="project-card project-featured">
          <div class="grid gap-8 lg:grid-cols-[1.05fr_0.95fr] lg:items-center">
            <div>
              <div class="flex flex-wrap items-center gap-3">
                <span class="project-index">{{ featuredProject.index }}</span>
                <span class="featured-pill">精选项目</span>
              </div>

              <h3 class="mt-4 text-2xl font-bold text-slate-100 md:text-3xl">{{ featuredProject.title }}</h3>
              <p class="mt-1.5 text-sm font-medium text-cyan-300/90">{{ featuredProject.subtitle }}</p>
              <p class="mt-4 text-sm leading-7 text-slate-400 md:text-base">{{ featuredProject.description }}</p>

              <ul class="mt-5 space-y-2.5">
                <li
                  v-for="highlight in featuredProject.highlights"
                  :key="highlight"
                  class="flex items-start gap-2.5 text-sm leading-6 text-slate-300"
                >
                  <CircleCheck :size="16" class="mt-1 shrink-0 text-cyan-300" />
                  <span>{{ highlight }}</span>
                </li>
              </ul>

              <div class="mt-5 flex flex-wrap gap-2">
                <span v-for="tech in featuredProject.tech" :key="tech" class="tag">{{ tech }}</span>
              </div>

              <div class="mt-6 flex flex-wrap gap-3">
                <a
                  v-for="link in featuredProject.links"
                  :key="link.label"
                  :href="link.url"
                  :target="link.url.startsWith('http') ? '_blank' : undefined"
                  :rel="link.url.startsWith('http') ? 'noreferrer' : undefined"
                  class="project-link"
                  :class="{ primary: link.type === 'code' }"
                >
                  <component :is="link.type === 'code' ? GithubIcon : ArrowUpRight" :size="15" />
                  {{ link.label }}
                </a>
              </div>
            </div>

            <ProjectVisual
              :index="featuredProject.index"
              :title="featuredProject.subtitle"
              :tone="featuredProject.tone"
            />
          </div>
        </article>

        <div class="grid gap-6 md:grid-cols-2">
          <article
            v-for="(project, index) in otherProjects"
            :key="project.index"
            v-reveal="index * 100"
            class="project-card"
          >
            <ProjectVisual :index="project.index" :title="project.subtitle" :tone="project.tone" compact />

            <div class="p-6 md:p-7">
              <div class="flex items-center justify-between gap-3">
                <span class="project-index">{{ project.index }}</span>
                <ArrowUpRight :size="18" class="text-slate-600" />
              </div>

              <h3 class="mt-4 text-xl font-semibold text-slate-100">{{ project.title }}</h3>
              <p class="mt-1 text-sm font-medium text-cyan-300/80">{{ project.subtitle }}</p>
              <p class="mt-3 text-sm leading-6 text-slate-400">{{ project.description }}</p>

              <ul class="mt-4 space-y-2">
                <li
                  v-for="highlight in project.highlights"
                  :key="highlight"
                  class="flex items-start gap-2 text-xs leading-5 text-slate-400"
                >
                  <CircleCheck :size="14" class="mt-0.5 shrink-0 text-cyan-300/80" />
                  <span>{{ highlight }}</span>
                </li>
              </ul>

              <div class="mt-4 flex flex-wrap gap-2">
                <span v-for="tech in project.tech" :key="tech" class="tag">{{ tech }}</span>
              </div>

              <div class="mt-5 flex flex-wrap gap-3">
                <a
                  v-for="link in project.links"
                  :key="link.label"
                  :href="link.url"
                  :target="link.url.startsWith('http') ? '_blank' : undefined"
                  :rel="link.url.startsWith('http') ? 'noreferrer' : undefined"
                  class="project-link"
                >
                  <component :is="link.type === 'code' ? GithubIcon : ArrowUpRight" :size="15" />
                  {{ link.label }}
                </a>
              </div>
            </div>
          </article>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.project-card {
  position: relative;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 1.25rem;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.72), rgba(8, 12, 24, 0.85));
  transition: transform 0.35s ease, border-color 0.35s ease, box-shadow 0.35s ease;
}

.project-card::before {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(600px circle at 50% 0%, rgba(34, 211, 238, 0.08), transparent 60%);
  opacity: 0;
  transition: opacity 0.35s ease;
  pointer-events: none;
}

.project-card:hover {
  border-color: rgba(34, 211, 238, 0.32);
  box-shadow: 0 24px 60px -32px rgba(34, 211, 238, 0.45);
  transform: translateY(-4px);
}

.project-card:hover::before {
  opacity: 1;
}

.project-featured {
  padding: 1.5rem;
}

@media (min-width: 1024px) {
  .project-featured {
    padding: 2rem;
  }
}

.project-index {
  font-family: var(--font-mono);
  font-size: 0.72rem;
  letter-spacing: 0.18em;
  color: rgba(103, 232, 249, 0.75);
}

.featured-pill {
  display: inline-flex;
  border: 1px solid rgba(129, 140, 248, 0.35);
  border-radius: 9999px;
  padding: 0.28rem 0.65rem;
  background: rgba(129, 140, 248, 0.1);
  font-size: 0.68rem;
  letter-spacing: 0.08em;
  color: #c7d2fe;
}

.project-link {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 0.7rem;
  padding: 0.55rem 0.85rem;
  background: rgba(255, 255, 255, 0.03);
  font-size: 0.8rem;
  font-weight: 500;
  color: #cbd5e1;
  transition: color 0.25s ease, border-color 0.25s ease, background 0.25s ease, transform 0.25s ease;
}

.project-link:hover {
  border-color: rgba(34, 211, 238, 0.45);
  background: rgba(34, 211, 238, 0.08);
  color: #a5f3fc;
  transform: translateY(-2px);
}

.project-link.primary {
  border-color: rgba(34, 211, 238, 0.35);
  background: rgba(34, 211, 238, 0.1);
  color: #a5f3fc;
}
</style>
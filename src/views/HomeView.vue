<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import IntroOverlay from '../components/IntroOverlay.vue'
import SiteNav from '../components/SiteNav.vue'
import HeroSection from '../components/HeroSection.vue'
import AboutSection from '../components/AboutSection.vue'
import SkillsSection from '../components/SkillsSection.vue'
import ProjectsSection from '../components/ProjectsSection.vue'
import ExperienceSection from '../components/ExperienceSection.vue'
import ContactSection from '../components/ContactSection.vue'
import SiteFooter from '../components/SiteFooter.vue'
import { loadProfile, profile } from '../composables/useProfile'

let introPlayed = false

const router = useRouter()
const prefersReducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
const showIntro = ref(!prefersReducedMotion && !introPlayed)
const entered = ref(prefersReducedMotion || introPlayed)

onMounted(() => {
  introPlayed = true
  void loadProfile()
    .then(() => {
      if (router.currentRoute.value.name === 'home') {
        document.title = `${profile.name} | ${profile.role}`
      }
    })
    .catch(() => undefined)
})
</script>

<template>
  <div class="relative min-h-screen overflow-x-clip bg-[#05070f] text-slate-200">
    <IntroOverlay v-if="showIntro" @reveal="entered = true" @done="showIntro = false" />

    <SiteNav :entered="entered" />

    <main>
      <HeroSection :entered="entered" />
      <AboutSection />
      <SkillsSection />
      <ProjectsSection />
      <ExperienceSection />
      <ContactSection />
    </main>

    <SiteFooter />
  </div>
</template>
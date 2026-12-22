<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { Menu, Settings, X } from '@lucide/vue'
import GithubIcon from './GithubIcon.vue'
import { profile } from '../composables/useProfile'

defineProps<{
  entered: boolean
}>()

const sections = [
  { id: 'home', label: '首页' },
  { id: 'about', label: '关于我' },
  { id: 'skills', label: '技能' },
  { id: 'projects', label: '项目' },
  { id: 'experience', label: '经历' },
  { id: 'contact', label: '联系' },
]

const active = ref('home')
const menuOpen = ref(false)
const scrolled = ref(false)
let sectionObserver: IntersectionObserver | null = null

function handleScroll() {
  scrolled.value = window.scrollY > 24
}

function closeMenu() {
  menuOpen.value = false
}

onMounted(() => {
  handleScroll()
  window.addEventListener('scroll', handleScroll, { passive: true })

  sectionObserver = new IntersectionObserver(
    (entries) => {
      for (const entry of entries) {
        if (entry.isIntersecting) active.value = entry.target.id
      }
    },
    { rootMargin: '-42% 0px -52% 0px', threshold: 0 },
  )

  for (const section of sections) {
    const element = document.getElementById(section.id)
    if (element) sectionObserver.observe(element)
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', handleScroll)
  sectionObserver?.disconnect()
})
</script>

<template>
  <header class="site-header" :class="{ 'is-entered': entered, 'is-scrolled': scrolled }">
    <div class="container-page flex h-16 items-center justify-between gap-3">
      <a href="#home" class="brand" aria-label="回到首页" @click="closeMenu">
        <span class="brand-mark">
          <img v-if="profile.avatarUrl" :src="profile.avatarUrl" :alt="profile.name" />
          <template v-else>{{ profile.initials }}</template>
        </span>
        <span class="brand-name">{{ profile.name }}</span>
      </a>

      <nav class="hidden items-center gap-1 lg:flex" aria-label="主导航">
        <a
          v-for="item in sections"
          :key="item.id"
          :href="`#${item.id}`"
          class="nav-link"
          :class="{ 'is-active': active === item.id }"
        >
          {{ item.label }}
        </a>
      </nav>

      <div class="flex items-center gap-2.5">
        <a
          :href="profile.github"
          target="_blank"
          rel="noreferrer"
          class="icon-btn inline-flex"
          aria-label="访问 GitHub 主页"
        >
          <GithubIcon :size="18" />
        </a>
        <RouterLink
          to="/admin"
          class="admin-link"
          title="管理后台"
          aria-label="进入管理后台"
          @click="closeMenu"
        >
          <Settings :size="17" />
          <span class="admin-link-text">管理</span>
        </RouterLink>
        <button
          type="button"
          class="icon-btn inline-flex lg:hidden"
          :aria-expanded="menuOpen"
          aria-label="切换导航菜单"
          @click="menuOpen = !menuOpen"
        >
          <Menu v-if="!menuOpen" :size="20" />
          <X v-else :size="20" />
        </button>
      </div>
    </div>

    <Transition name="menu">
      <nav v-if="menuOpen" class="mobile-nav lg:hidden" aria-label="移动端导航">
        <a
          v-for="item in sections"
          :key="item.id"
          :href="`#${item.id}`"
          class="mobile-link"
          :class="{ 'is-active': active === item.id }"
          @click="closeMenu"
        >
          {{ item.label }}
        </a>
        <RouterLink to="/admin" class="mobile-link mobile-link-admin" @click="closeMenu">
          管理后台
        </RouterLink>
      </nav>
    </Transition>
  </header>
</template>

<style scoped>
.site-header {
  position: fixed;
  top: 0;
  right: 0;
  left: 0;
  z-index: 50;
  border-bottom: 1px solid transparent;
  transform: translateY(-100%);
  transition: transform 0.85s cubic-bezier(0.22, 1, 0.36, 1) 0.15s, background-color 0.3s ease,
    border-color 0.3s ease, backdrop-filter 0.3s ease;
}

.site-header.is-entered {
  transform: translateY(0);
}

.site-header.is-scrolled {
  border-bottom-color: rgba(255, 255, 255, 0.08);
  background: rgba(5, 7, 15, 0.82);
  -webkit-backdrop-filter: blur(16px);
  backdrop-filter: blur(16px);
}

.brand {
  display: inline-flex;
  min-width: 0;
  align-items: center;
  gap: 0.65rem;
}

.brand-mark {
  display: inline-flex;
  width: 2rem;
  height: 2rem;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border-radius: 0.55rem;
  background: linear-gradient(135deg, #67e8f9, #818cf8);
  box-shadow: 0 0 24px -8px rgba(34, 211, 238, 0.8);
  color: #04121a;
  font-family: var(--font-mono);
  font-size: 0.72rem;
  font-weight: 700;
}

.brand-mark img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.brand-name {
  overflow: hidden;
  font-size: 0.92rem;
  font-weight: 600;
  letter-spacing: 0.02em;
  color: #e2e8f0;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.nav-link {
  position: relative;
  border-radius: 0.6rem;
  padding: 0.55rem 0.9rem;
  font-size: 0.86rem;
  color: #94a3b8;
  transition: color 0.25s ease;
}

.nav-link:hover {
  color: #e2e8f0;
}

.nav-link.is-active {
  color: #f1f5f9;
}

.nav-link.is-active::after {
  content: '';
  position: absolute;
  bottom: 0.15rem;
  left: 50%;
  width: 0.3rem;
  height: 0.3rem;
  border-radius: 9999px;
  background: #22d3ee;
  box-shadow: 0 0 10px rgba(34, 211, 238, 0.9);
  transform: translateX(-50%);
}

.icon-btn {
  width: 2.35rem;
  height: 2.35rem;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 0.7rem;
  background: rgba(255, 255, 255, 0.03);
  color: #94a3b8;
  cursor: pointer;
  transition: color 0.25s ease, border-color 0.25s ease, background 0.25s ease, transform 0.25s ease;
}

.icon-btn:hover {
  border-color: rgba(34, 211, 238, 0.4);
  background: rgba(34, 211, 238, 0.08);
  color: #a5f3fc;
  transform: translateY(-1px);
}

.admin-link {
  display: inline-flex;
  height: 2.35rem;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  gap: 0.4rem;
  border: 1px solid rgba(34, 211, 238, 0.22);
  border-radius: 0.7rem;
  padding: 0 0.8rem;
  background: rgba(34, 211, 238, 0.06);
  font-size: 0.8rem;
  font-weight: 500;
  color: #a5f3fc;
  transition: border-color 0.25s ease, background 0.25s ease, color 0.25s ease, transform 0.25s ease;
}

.admin-link:hover {
  border-color: rgba(34, 211, 238, 0.5);
  background: rgba(34, 211, 238, 0.13);
  color: #ecfeff;
  transform: translateY(-1px);
}

.mobile-nav {
  position: absolute;
  top: 100%;
  right: 0;
  left: 0;
  padding: 0.5rem 1.5rem 1rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  background: rgba(5, 7, 15, 0.96);
  -webkit-backdrop-filter: blur(18px);
  backdrop-filter: blur(18px);
}

.mobile-link {
  display: block;
  padding: 0.75rem 0.25rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  font-size: 0.92rem;
  color: #94a3b8;
}

.mobile-link.is-active {
  color: #67e8f9;
}

.mobile-link-admin {
  color: #67e8f9;
}

.menu-enter-active,
.menu-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}

.menu-enter-from,
.menu-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

@media (max-width: 639px) {
  .admin-link {
    width: 2.35rem;
    padding: 0;
  }

  .admin-link-text {
    display: none;
  }
}
</style>
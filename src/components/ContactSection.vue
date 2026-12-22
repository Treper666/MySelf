<script setup lang="ts">
import { onBeforeUnmount, ref } from 'vue'
import { Check, Copy, Mail } from '@lucide/vue'
import GithubIcon from './GithubIcon.vue'
import { profile } from '../composables/useProfile'

const copied = ref(false)
let copyTimer: number | undefined

async function copyEmail() {
  try {
    await navigator.clipboard.writeText(profile.email)
  } catch {
    const textarea = document.createElement('textarea')
    textarea.value = profile.email
    textarea.style.position = 'fixed'
    textarea.style.opacity = '0'
    document.body.appendChild(textarea)
    textarea.select()
    document.execCommand('copy')
    textarea.remove()
  }

  copied.value = true
  if (copyTimer) window.clearTimeout(copyTimer)
  copyTimer = window.setTimeout(() => {
    copied.value = false
  }, 2000)
}

onBeforeUnmount(() => {
  if (copyTimer) window.clearTimeout(copyTimer)
})
</script>

<template>
  <section id="contact" class="section relative overflow-hidden">
    <div class="container-page">
      <div v-reveal class="contact-panel">
        <div class="contact-glow" aria-hidden="true" />

        <div class="relative z-10 mx-auto max-w-2xl text-center">
          <p class="font-mono text-xs tracking-[0.3em] text-cyan-300/80">05 — CONTACT</p>
          <h2 class="mt-4 text-3xl font-bold tracking-tight text-slate-100 md:text-4xl">
            有合适的岗位或想法？<br class="hidden sm:block" />欢迎随时联系我。
          </h2>
          <p class="mt-4 text-base leading-7 text-slate-400">
            我目前正在寻找新的工作机会，期待与你交流。无论是全职岗位、项目合作，还是技术探讨，都欢迎发送邮件。
          </p>

          <div class="mt-8 flex flex-wrap items-center justify-center gap-3">
            <a :href="`mailto:${profile.email}`" class="btn btn-primary">
              <Mail :size="17" />
              发送邮件
            </a>
            <button type="button" class="btn btn-ghost" @click="copyEmail">
              <component :is="copied ? Check : Copy" :size="17" />
              {{ copied ? '已复制' : '复制邮箱' }}
            </button>
            <a :href="profile.github" target="_blank" rel="noreferrer" class="btn btn-ghost">
              <GithubIcon :size="17" />
              GitHub
            </a>
          </div>

          <p class="mt-6 font-mono text-sm text-slate-500">{{ profile.email }}</p>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.contact-panel {
  position: relative;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 1.75rem;
  padding: 3.5rem 1.5rem;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.85), rgba(8, 12, 24, 0.9));
}

.contact-glow {
  position: absolute;
  inset: -40% 20% auto;
  height: 360px;
  background: radial-gradient(closest-side, rgba(34, 211, 238, 0.22), rgba(129, 140, 248, 0.12), transparent);
  filter: blur(20px);
  pointer-events: none;
}

@media (min-width: 768px) {
  .contact-panel {
    padding: 4.5rem 3rem;
  }
}
</style>
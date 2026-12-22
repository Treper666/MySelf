<script setup lang="ts">
import { profile } from '../composables/useProfile'

const year = new Date().getFullYear()
</script>

<template>
  <footer class="border-t border-white/5 py-8">
    <div class="container-page flex flex-col items-center justify-between gap-4 text-sm text-slate-500 sm:flex-row">
      <p>© {{ year }} {{ profile.name }}. All rights reserved.</p>
      <div class="flex flex-wrap items-center justify-center gap-5">
        <p class="font-mono text-xs">Built with Vue 3 · Vite · Tailwind CSS</p>
        <a href="#home" class="footer-top">回到顶部 ↑</a>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.footer-top {
  font-size: 0.78rem;
  color: #64748b;
  transition: color 0.25s ease;
}

.footer-top:hover {
  color: #67e8f9;
}
</style>
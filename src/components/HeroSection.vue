<script setup lang="ts">
import { ref } from 'vue'
import { ArrowRight, Download, Mail } from '@lucide/vue'
import GithubIcon from './GithubIcon.vue'
import { profile } from '../composables/useProfile'

defineProps<{
  entered: boolean
}>()

const heroRef = ref<HTMLElement | null>(null)

function handlePointerMove(event: PointerEvent) {
  const element = heroRef.value
  if (!element) return
  const rect = element.getBoundingClientRect()
  element.style.setProperty('--mx', `${event.clientX - rect.left}px`)
  element.style.setProperty('--my', `${event.clientY - rect.top}px`)
}
</script>

<template>
  <section
    id="home"
    ref="heroRef"
    class="hero relative flex min-h-screen items-center overflow-hidden pb-20 pt-28 md:pb-24 md:pt-32"
    :class="{ 'is-entered': entered }"
    @pointermove="handlePointerMove"
  >
    <div class="hero-grid-bg" aria-hidden="true" />
    <div class="hero-spotlight" aria-hidden="true" />
    <div class="hero-orb hero-orb-1" aria-hidden="true" />
    <div class="hero-orb hero-orb-2" aria-hidden="true" />

    <div class="container-page relative z-10">
      <div class="grid items-center gap-14 lg:grid-cols-[1.12fr_0.88fr] lg:gap-12">
        <div class="hero-copy">
          <div class="hero-item status-badge" style="--d: 40ms">
            <span class="status-dot" />
            {{ profile.status }}
          </div>

          <p class="hero-item hero-greeting" style="--d: 120ms">HELLO, I'M</p>

          <h1 class="hero-item hero-title" style="--d: 200ms">
            <span class="hero-name">{{ profile.name }}</span><span class="text-gradient">.</span>
          </h1>

          <div class="hero-item hero-role" style="--d: 280ms">
            <span>{{ profile.role }}</span>
            <span class="hero-role-sep" />
            <span class="text-slate-400">{{ profile.focus }}</span>
          </div>

          <p class="hero-item hero-desc" style="--d: 360ms">{{ profile.heroTagline }}</p>

          <div class="hero-item hero-actions" style="--d: 440ms">
            <a href="#projects" class="btn btn-primary">
              查看项目
              <ArrowRight :size="17" />
            </a>
            <a v-if="profile.resumeUrl" :href="profile.resumeUrl" download class="btn btn-ghost">
              <Download :size="17" />
              下载简历
            </a>
            <a :href="profile.github" target="_blank" rel="noreferrer" class="hero-icon-link" aria-label="GitHub">
              <GithubIcon :size="18" />
            </a>
            <a :href="`mailto:${profile.email}`" class="hero-icon-link" aria-label="发送邮件">
              <Mail :size="18" />
            </a>
          </div>

          <div class="hero-item hero-stats" style="--d: 540ms">
            <div v-for="stat in profile.heroStats" :key="stat.label" class="hero-stat">
              <span class="hero-stat-value">{{ stat.value }}</span>
              <span class="hero-stat-label">{{ stat.label }}</span>
            </div>
          </div>
        </div>

        <div class="hero-visual" aria-hidden="true">
          <div class="hero-visual-inner">
            <div class="hero-ring" />
            <div class="code-card">
              <div class="code-card-head">
                <div class="code-dots">
                  <span class="code-dot red" />
                  <span class="code-dot yellow" />
                  <span class="code-dot green" />
                </div>
                <span class="font-mono text-xs text-slate-500">developer.ts</span>
                <span class="font-mono text-[10px] text-cyan-300/70">● online</span>
              </div>
              <div class="code-body">
                <div class="code-line"><span class="c-key">const</span> <span class="c-var">developer</span> = {</div>
                <div class="code-line indent"><span class="c-prop">name</span>: <span class="c-str">'{{ profile.name }}'</span>,</div>
                <div class="code-line indent"><span class="c-prop">role</span>: <span class="c-str">'{{ profile.role }}'</span>,</div>
                <div class="code-line indent"><span class="c-prop">focus</span>: <span class="c-str">'{{ profile.focus }}'</span>,</div>
                <div class="code-line indent">
                  <span class="c-prop">stack</span>: [<span class="c-str">'{{ profile.codeStack[0] }}'</span>,
                  <span class="c-str">'{{ profile.codeStack[1] }}'</span>,
                  <span class="c-str">'{{ profile.codeStack[2] }}'</span>],
                </div>
                <div class="code-line indent"><span class="c-prop">openToWork</span>: <span class="c-bool">true</span>,</div>
                <div class="code-line">};</div>
              </div>
              <div class="code-card-foot">{{ profile.codeNote }}</div>
            </div>
            <div class="float-chip chip-1">Vue 3 · TypeScript</div>
            <div class="float-chip chip-2">{{ profile.codeStack[0] }} · Spring Boot</div>
            <div class="float-chip chip-3">Clean Code</div>
          </div>
        </div>
      </div>
    </div>

    <a href="#about" class="scroll-hint" aria-label="向下滚动到关于我">
      <span class="scroll-mouse"><span class="scroll-wheel" /></span>
      <span>SCROLL</span>
    </a>
  </section>
</template>

<style scoped>
.hero {
  --mx: 50%;
  --my: 35%;
}

.hero-grid-bg {
  position: absolute;
  inset: 0;
  background-image: linear-gradient(rgba(148, 163, 184, 0.07) 1px, transparent 1px),
    linear-gradient(90deg, rgba(148, 163, 184, 0.07) 1px, transparent 1px);
  background-size: 64px 64px;
  -webkit-mask-image: radial-gradient(ellipse 80% 70% at 50% 40%, #000 35%, transparent 78%);
  mask-image: radial-gradient(ellipse 80% 70% at 50% 40%, #000 35%, transparent 78%);
}

.hero-spotlight {
  position: absolute;
  inset: 0;
  pointer-events: none;
  background: radial-gradient(600px circle at var(--mx) var(--my), rgba(34, 211, 238, 0.12), transparent 65%);
  transition: background 0.2s ease;
}

.hero-orb {
  position: absolute;
  border-radius: 9999px;
  filter: blur(90px);
  opacity: 0.45;
  pointer-events: none;
}

.hero-orb-1 {
  top: -120px;
  right: -80px;
  width: 420px;
  height: 420px;
  background: radial-gradient(circle, rgba(34, 211, 238, 0.5), transparent 70%);
  animation: orbDrift 14s ease-in-out infinite;
}

.hero-orb-2 {
  bottom: -140px;
  left: -100px;
  width: 380px;
  height: 380px;
  background: radial-gradient(circle, rgba(129, 140, 248, 0.45), transparent 70%);
  animation: orbDrift 18s ease-in-out infinite reverse;
}

.hero-item {
  opacity: 0;
  transform: translateY(26px);
  filter: blur(8px);
  transition: opacity 0.85s cubic-bezier(0.22, 1, 0.36, 1), transform 0.85s cubic-bezier(0.22, 1, 0.36, 1),
    filter 0.85s ease;
  transition-delay: var(--d, 0ms);
}

.hero.is-entered .hero-item {
  opacity: 1;
  transform: translateY(0);
  filter: blur(0);
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 0.55rem;
  margin-bottom: 1.5rem;
  border: 1px solid rgba(34, 211, 238, 0.25);
  border-radius: 9999px;
  padding: 0.4rem 0.8rem;
  background: rgba(34, 211, 238, 0.07);
  font-size: 0.78rem;
  color: #a5f3fc;
}

.status-dot {
  position: relative;
  width: 0.5rem;
  height: 0.5rem;
  border-radius: 9999px;
  background: #34d399;
  box-shadow: 0 0 0 4px rgba(52, 211, 153, 0.14);
}

.status-dot::after {
  content: '';
  position: absolute;
  inset: -4px;
  border: 1px solid rgba(52, 211, 153, 0.55);
  border-radius: 9999px;
  animation: pulseDot 2.4s ease-out infinite;
}

.hero-greeting {
  margin: 0 0 0.75rem;
  font-family: var(--font-mono);
  font-size: 0.75rem;
  letter-spacing: 0.32em;
  color: rgba(103, 232, 249, 0.8);
}

@property --hero-angle {
  syntax: '<angle>';
  initial-value: 0deg;
  inherits: false;
}

.hero-title {
  position: relative;
  display: inline-flex;
  width: fit-content;
  align-items: baseline;
  isolation: isolate;
  margin: 0;
  font-size: clamp(3.2rem, 9vw, 6rem);
  font-weight: 800;
  line-height: 1.04;
  letter-spacing: -0.03em;
  color: #f8fafc;
}

.hero-name,
.hero-title .text-gradient {
  position: relative;
  z-index: 1;
}

.hero-title::before,
.hero-title::after {
  content: '';
  position: absolute;
  pointer-events: none;
}

.hero-title::before {
  inset: 0.02em -0.25em -0.06em -0.2em;
  z-index: -1;
  border-radius: 0.26em;
  padding: 1px;
  background:
    conic-gradient(
      from var(--hero-angle),
      transparent 0deg 26deg,
      rgba(34, 211, 238, 0.18) 48deg,
      rgba(34, 211, 238, 1) 82deg,
      rgba(129, 140, 248, 1) 112deg,
      rgba(129, 140, 248, 0.16) 142deg,
      transparent 172deg 360deg
    ),
    linear-gradient(135deg, rgba(34, 211, 238, 0.24), rgba(129, 140, 248, 0.2));
  -webkit-mask: linear-gradient(#000 0 0) content-box, linear-gradient(#000 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#000 0 0) content-box, linear-gradient(#000 0 0);
  mask-composite: exclude;
  filter: drop-shadow(0 0 6px rgba(34, 211, 238, 0.5));
  opacity: 0.94;
  animation: heroLightOrbit 5.2s linear infinite;
}

.hero-title::after {
  inset: 0em -0.42em -0.12em -0.36em;
  z-index: -2;
  border-radius: 999px;
  background: conic-gradient(
    from var(--hero-angle),
    transparent 0deg 35deg,
    rgba(34, 211, 238, 0.64) 78deg,
    rgba(129, 140, 248, 0.68) 118deg,
    transparent 165deg 360deg
  );
  filter: blur(24px);
  opacity: 0.68;
  animation: heroLightOrbit 7.4s linear infinite reverse;
}

.hero-role {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.75rem;
  margin-top: 1rem;
  font-size: clamp(1.05rem, 2.2vw, 1.35rem);
  font-weight: 500;
  color: #e2e8f0;
}

.hero-role-sep {
  width: 1.6rem;
  height: 1px;
  background: rgba(148, 163, 184, 0.5);
}

.hero-desc {
  max-width: 34rem;
  margin: 1.5rem 0 0;
  font-size: 0.98rem;
  line-height: 1.9;
  color: #94a3b8;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.75rem;
  margin-top: 2rem;
}

.hero-icon-link {
  display: inline-flex;
  width: 2.85rem;
  height: 2.85rem;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 0.85rem;
  background: rgba(255, 255, 255, 0.03);
  color: #94a3b8;
  transition: color 0.25s ease, border-color 0.25s ease, background 0.25s ease, transform 0.25s ease;
}

.hero-icon-link:hover {
  border-color: rgba(34, 211, 238, 0.4);
  background: rgba(34, 211, 238, 0.08);
  color: #a5f3fc;
  transform: translateY(-2px);
}

.hero-stats {
  display: grid;
  max-width: 30rem;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 1rem;
  margin-top: 2.75rem;
  padding-top: 1.75rem;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.hero-stat {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

.hero-stat + .hero-stat {
  padding-left: 1rem;
  border-left: 1px solid rgba(255, 255, 255, 0.07);
}

.hero-stat-value {
  font-size: 1.6rem;
  font-weight: 700;
  line-height: 1;
  color: #f8fafc;
}

.hero-stat-label {
  font-size: 0.78rem;
  color: #64748b;
}

.hero-visual {
  position: relative;
  opacity: 0;
  transform: translateY(42px) scale(0.96);
  transition: opacity 1s cubic-bezier(0.22, 1, 0.36, 1), transform 1s cubic-bezier(0.22, 1, 0.36, 1);
  transition-delay: 320ms;
}

.hero.is-entered .hero-visual {
  opacity: 1;
  transform: translateY(0) scale(1);
}

.hero-visual-inner {
  position: relative;
  padding: 2rem 0;
  animation: floatY 7s ease-in-out infinite;
}

.hero-ring {
  position: absolute;
  top: -40px;
  right: -60px;
  width: 320px;
  height: 320px;
  border: 1px dashed rgba(34, 211, 238, 0.25);
  border-radius: 9999px;
  animation: spinSlow 30s linear infinite;
}

.hero-ring::before {
  content: '';
  position: absolute;
  top: 50%;
  left: -4px;
  width: 8px;
  height: 8px;
  border-radius: 9999px;
  background: #22d3ee;
  box-shadow: 0 0 16px rgba(34, 211, 238, 0.9);
}

.code-card {
  position: relative;
  z-index: 1;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 1.2rem;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.92), rgba(7, 11, 22, 0.96));
  box-shadow: 0 30px 80px -30px rgba(0, 0, 0, 0.8), 0 20px 60px -35px rgba(34, 211, 238, 0.55);
  -webkit-backdrop-filter: blur(14px);
  backdrop-filter: blur(14px);
}

.code-card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0.85rem 1.1rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.07);
  background: rgba(255, 255, 255, 0.02);
}

.code-dots {
  display: flex;
  gap: 0.4rem;
}

.code-dot {
  width: 0.62rem;
  height: 0.62rem;
  border-radius: 9999px;
}

.code-dot.red {
  background: #fb7185;
}

.code-dot.yellow {
  background: #fbbf24;
}

.code-dot.green {
  background: #34d399;
}

.code-body {
  overflow-x: auto;
  padding: 1.35rem 1.35rem 1.1rem;
  font-family: var(--font-mono);
  font-size: 0.82rem;
  line-height: 1.95;
  color: #cbd5e1;
}

.code-line {
  white-space: nowrap;
}

.code-line.indent {
  padding-left: 1.25rem;
}

.c-key {
  color: #c084fc;
}

.c-var {
  color: #67e8f9;
}

.c-prop {
  color: #93c5fd;
}

.c-str {
  color: #86efac;
}

.c-bool {
  color: #fca5a5;
}

.code-card-foot {
  padding: 0.75rem 1.35rem;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  font-family: var(--font-mono);
  font-size: 0.72rem;
  color: #475569;
}

.float-chip {
  position: absolute;
  z-index: 2;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 9999px;
  padding: 0.5rem 0.9rem;
  background: rgba(9, 14, 27, 0.88);
  box-shadow: 0 12px 30px -14px rgba(0, 0, 0, 0.9);
  font-family: var(--font-mono);
  font-size: 0.7rem;
  white-space: nowrap;
  color: #cbd5e1;
  -webkit-backdrop-filter: blur(10px);
  backdrop-filter: blur(10px);
}

.chip-1 {
  top: 6px;
  right: -8px;
  border-color: rgba(34, 211, 238, 0.3);
  color: #a5f3fc;
  animation: floatChip 5.4s ease-in-out infinite;
}

.chip-2 {
  bottom: 10px;
  left: -16px;
  border-color: rgba(129, 140, 248, 0.3);
  color: #c7d2fe;
  animation: floatChip 6.2s ease-in-out 0.8s infinite;
}

.chip-3 {
  right: -26px;
  bottom: 34%;
  animation: floatChip 7s ease-in-out 1.6s infinite;
}

.scroll-hint {
  position: absolute;
  bottom: 1.75rem;
  left: 50%;
  z-index: 10;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  transform: translateX(-50%);
  font-family: var(--font-mono);
  font-size: 0.62rem;
  letter-spacing: 0.28em;
  color: #475569;
  transition: color 0.25s ease;
}

.scroll-hint:hover {
  color: #67e8f9;
}

.scroll-mouse {
  display: flex;
  width: 1.15rem;
  height: 1.85rem;
  justify-content: center;
  padding-top: 0.3rem;
  border: 1px solid rgba(148, 163, 184, 0.4);
  border-radius: 9999px;
}

.scroll-wheel {
  width: 2px;
  height: 0.4rem;
  border-radius: 9999px;
  background: #67e8f9;
  animation: scrollWheel 2s ease-in-out infinite;
}

@keyframes pulseDot {
  0% {
    opacity: 0.9;
    transform: scale(0.7);
  }
  70%,
  100% {
    opacity: 0;
    transform: scale(1.8);
  }
}

@keyframes heroLightOrbit {
  to {
    --hero-angle: 360deg;
  }
}

@keyframes scrollWheel {
  0% {
    opacity: 1;
    transform: translateY(0);
  }
  70% {
    opacity: 0;
    transform: translateY(8px);
  }
  100% {
    opacity: 0;
    transform: translateY(0);
  }
}

@media (min-width: 768px) {
  .hero-desc {
    font-size: 1.05rem;
  }
}

@media (max-width: 1023px) {
  .hero-visual {
    width: 100%;
    max-width: 520px;
    margin-inline: auto;
  }

  .scroll-hint {
    display: none;
  }
}

@media (max-width: 639px) {
  .chip-1 {
    top: -6px;
    right: 0;
  }

  .chip-2 {
    bottom: -6px;
    left: 0;
  }

  .chip-3 {
    display: none;
  }

  .code-body {
    padding: 1rem;
    font-size: 0.72rem;
  }
}
</style>
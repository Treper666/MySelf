<script setup lang="ts">
withDefaults(
  defineProps<{
    index: string
    eyebrow: string
    title: string
    description?: string
    align?: 'left' | 'center'
  }>(),
  { align: 'left' },
)
</script>

<template>
  <div class="mb-12 max-w-2xl md:mb-16" :class="{ 'mx-auto text-center': align === 'center' }">
    <div class="flex items-center gap-3" :class="{ 'justify-center': align === 'center' }">
      <span class="font-mono text-xs tracking-[0.25em] text-cyan-300/80">
        {{ index }} — {{ eyebrow }}
      </span>
      <span class="h-px w-10 bg-gradient-to-r from-cyan-400/70 to-transparent" />
    </div>
    <h2 class="mt-4 text-3xl font-bold tracking-tight text-slate-100 md:text-4xl">{{ title }}</h2>
    <p v-if="description" class="mt-4 text-base leading-relaxed text-slate-400 md:text-lg">
      {{ description }}
    </p>
  </div>
</template>
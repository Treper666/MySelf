import { reactive } from 'vue'
import { getPublicProfile } from '../api/client'
import { profile as fallbackProfile, type Profile } from '../data/profile'

function cloneFallback(): Profile {
  return JSON.parse(JSON.stringify(fallbackProfile)) as Profile
}

function normalizeProfile(next: Profile): Profile {
  const fallback = cloneFallback()
  const about = next.about ?? fallback.about
  return {
    ...fallback,
    ...next,
    avatarUrl: next.avatarUrl ?? '',
    resumeUrl: next.resumeUrl ?? fallback.resumeUrl,
    heroStats: next.heroStats ?? fallback.heroStats,
    about: {
      paragraphs: about.paragraphs ?? [],
      highlights: about.highlights ?? [],
      facts: about.facts ?? [],
    },
    skills: next.skills ?? [],
    projects: next.projects ?? [],
    timeline: next.timeline ?? [],
    codeStack: next.codeStack?.length ? next.codeStack : fallback.codeStack,
  }
}

export const profile = reactive<Profile>(cloneFallback())

export const profileState = reactive({
  loaded: false,
  loading: false,
  error: '',
})

let pending: Promise<void> | null = null

export function applyProfile(next: Profile) {
  Object.assign(profile, normalizeProfile(next))
}

export function createProfileDraft(): Profile {
  return JSON.parse(JSON.stringify(profile)) as Profile
}

export async function loadProfile(force = false): Promise<void> {
  if (profileState.loaded && !force) return
  if (pending) return pending

  profileState.loading = true
  profileState.error = ''

  pending = getPublicProfile()
    .then((next) => {
      applyProfile(next)
      profileState.loaded = true
    })
    .catch((error: unknown) => {
      profileState.error = error instanceof Error ? error.message : '个人资料加载失败'
      throw error
    })
    .finally(() => {
      profileState.loading = false
      pending = null
    })

  return pending
}
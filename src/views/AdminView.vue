<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import {
  ArrowLeft,
  Check,
  CircleAlert,
  Eye,
  EyeOff,
  FileText,
  ImagePlus,
  LoaderCircle,
  LockKeyhole,
  LogOut,
  Plus,
  RotateCcw,
  Save,
  ShieldCheck,
  Trash2,
  Upload,
} from '@lucide/vue'
import type { Profile, Project, ProjectLink, SkillGroup, SkillIcon, Tone } from '../data/profile'
import {
  ApiError,
  changePassword,
  clearToken,
  getMe,
  getToken,
  login,
  setToken,
  updateProfile,
  uploadFile,
} from '../api/client'
import { applyProfile, createProfileDraft, loadProfile, profileState } from '../composables/useProfile'
import TagInput from '../components/admin/TagInput.vue'

type TabKey = 'basic' | 'about' | 'skills' | 'projects' | 'timeline' | 'account'

const tabs: Array<{ key: TabKey; label: string }> = [
  { key: 'basic', label: '基础资料' },
  { key: 'about', label: '关于我' },
  { key: 'skills', label: '专业技能' },
  { key: 'projects', label: '项目作品' },
  { key: 'timeline', label: '经历时间线' },
  { key: 'account', label: '账号与安全' },
]

const checking = ref(true)
const authenticated = ref(false)
const username = ref('')
const loginForm = reactive({ username: 'admin', password: '' })
const showPassword = ref(false)
const loginLoading = ref(false)
const loginError = ref('')

const activeTab = ref<TabKey>('basic')
const draft = reactive<Profile>(createProfileDraft())
const savedSnapshot = ref(JSON.stringify(draft))
const saving = ref(false)
const uploading = ref<'avatar' | 'resume' | null>(null)
const avatarInput = ref<HTMLInputElement | null>(null)
const resumeInput = ref<HTMLInputElement | null>(null)
const notice = reactive<{ type: 'success' | 'error'; message: string }>({
  type: 'success',
  message: '',
})

const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: '',
})
const passwordLoading = ref(false)
const passwordError = ref('')
const passwordSuccess = ref('')

const isDirty = computed(() => JSON.stringify(draft) !== savedSnapshot.value)

function getErrorMessage(error: unknown) {
  return error instanceof Error ? error.message : '操作失败，请稍后重试'
}

function showNotice(type: 'success' | 'error', message: string) {
  notice.type = type
  notice.message = message
}

function syncDraft() {
  const latest = createProfileDraft()
  Object.assign(draft, latest)
  savedSnapshot.value = JSON.stringify(latest)
}

async function loadLatestProfile() {
  try {
    await loadProfile(true)
    return true
  } catch {
    return false
  }
}

function handleLogout() {
  clearToken()
  authenticated.value = false
  username.value = ''
  loginForm.password = ''
  activeTab.value = 'basic'
  loginError.value = ''
  notice.message = ''
}

onMounted(async () => {
  await loadLatestProfile()

  if (getToken()) {
    try {
      const me = await getMe()
      username.value = me.username
      authenticated.value = true
      await loadLatestProfile()
    } catch (error) {
      if (error instanceof ApiError && error.status === 401) clearToken()
      loginError.value = getErrorMessage(error)
    }
  }

  syncDraft()
  checking.value = false
})

async function handleLogin() {
  loginError.value = ''
  if (!loginForm.username.trim() || !loginForm.password) {
    loginError.value = '请输入用户名和密码'
    return
  }

  loginLoading.value = true
  try {
    const result = await login(loginForm.username.trim(), loginForm.password)
    setToken(result.token)
    username.value = result.username
    authenticated.value = true
    loginForm.password = ''
    await loadLatestProfile()
    syncDraft()
  } catch (error) {
    loginError.value = getErrorMessage(error)
  } finally {
    loginLoading.value = false
  }
}

async function handleSave() {
  if (!draft.name.trim() || !draft.initials.trim() || !draft.role.trim()) {
    activeTab.value = 'basic'
    showNotice('error', '姓名、姓名缩写和职位不能为空')
    return
  }

  saving.value = true
  try {
    const payload = JSON.parse(JSON.stringify(draft)) as Profile
    const saved = await updateProfile(payload)
    applyProfile(saved)
    syncDraft()
    showNotice('success', '资料已保存，个人主页内容已同步更新')
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) {
      handleLogout()
      loginError.value = '登录已过期，请重新登录'
      return
    }
    showNotice('error', getErrorMessage(error))
  } finally {
    saving.value = false
  }
}

function resetDraft() {
  syncDraft()
  showNotice('success', '已还原为上次保存的内容')
}

function openAvatarPicker() {
  avatarInput.value?.click()
}

function openResumePicker() {
  resumeInput.value?.click()
}

async function handleUpload(type: 'avatar' | 'resume', event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return

  uploading.value = type
  try {
    const result = await uploadFile(file, type)
    if (type === 'avatar') {
      draft.avatarUrl = result.url
    } else {
      draft.resumeUrl = result.url
    }
    showNotice('success', `${type === 'avatar' ? '头像' : '简历'}上传成功，请点击“保存更改”`)
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) {
      handleLogout()
      loginError.value = '登录已过期，请重新登录'
      return
    }
    showNotice('error', getErrorMessage(error))
  } finally {
    uploading.value = null
    input.value = ''
  }
}

function setSkillIcon(group: SkillGroup, event: Event) {
  group.icon = (event.target as HTMLSelectElement).value as SkillIcon
}

function setProjectTone(project: Project, event: Event) {
  project.tone = (event.target as HTMLSelectElement).value as Tone
}

function setLinkType(link: ProjectLink, event: Event) {
  link.type = (event.target as HTMLSelectElement).value as ProjectLink['type']
}

function addSkill() {
  draft.skills.push({ icon: 'server', title: '', description: '', items: [] })
}

function addProject() {
  draft.projects.push({
    index: String(draft.projects.length + 1).padStart(2, '0'),
    title: '',
    subtitle: '',
    description: '',
    highlights: [],
    tech: [],
    links: [],
    tone: 'cyan',
    featured: draft.projects.length === 0,
  })
}

function addProjectLink(project: Project) {
  project.links.push({ label: '查看源码', url: '', type: 'code' })
}

function addTimeline() {
  draft.timeline.push({ period: '', title: '', org: '', description: '', tags: [] })
}

async function handleChangePassword() {
  passwordError.value = ''
  passwordSuccess.value = ''

  if (!passwordForm.currentPassword || !passwordForm.newPassword) {
    passwordError.value = '请填写当前密码和新密码'
    return
  }
  if (passwordForm.newPassword.length < 6) {
    passwordError.value = '新密码至少需要 6 位'
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    passwordError.value = '两次输入的新密码不一致'
    return
  }

  passwordLoading.value = true
  try {
    const result = await changePassword(passwordForm.currentPassword, passwordForm.newPassword)
    passwordSuccess.value = result.message || '密码修改成功'
    passwordForm.currentPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) {
      handleLogout()
      loginError.value = '登录已过期，请重新登录'
      return
    }
    passwordError.value = getErrorMessage(error)
  } finally {
    passwordLoading.value = false
  }
}
</script>

<template>
  <div class="admin-shell">
    <div class="admin-aurora" aria-hidden="true" />

    <div v-if="checking" class="admin-center">
      <LoaderCircle :size="28" class="spin" />
      <p>正在检查登录状态…</p>
    </div>

    <main v-else-if="!authenticated" class="login-wrap">
      <div class="login-card">
        <RouterLink to="/" class="back-link">
          <ArrowLeft :size="15" />
          返回个人主页
        </RouterLink>

        <div class="login-badge">
          <ShieldCheck :size="25" />
        </div>
        <p class="eyebrow">ADMIN CONSOLE</p>
        <h1>管理后台</h1>
        <p class="login-desc">
          登录后可编辑个人信息、上传头像与简历。所有内容会保存到 MySQL 数据库，并同步展示在个人主页。
        </p>

        <form class="form-stack" @submit.prevent="handleLogin">
          <label class="field">
            <span>用户名</span>
            <input
              v-model="loginForm.username"
              class="input"
              name="username"
              autocomplete="username"
              placeholder="请输入管理员用户名"
            />
          </label>

          <label class="field">
            <span>密码</span>
            <span class="input-group">
              <input
                v-model="loginForm.password"
                class="input"
                :type="showPassword ? 'text' : 'password'"
                name="password"
                autocomplete="current-password"
                placeholder="请输入密码"
              />
              <button
                type="button"
                class="input-action"
                :aria-label="showPassword ? '隐藏密码' : '显示密码'"
                @click="showPassword = !showPassword"
              >
                <component :is="showPassword ? EyeOff : Eye" :size="16" />
              </button>
            </span>
          </label>

          <p v-if="loginError" class="alert error" role="alert">
            <CircleAlert :size="16" />
            <span>{{ loginError }}</span>
          </p>

          <button type="submit" class="btn btn-primary w-full" :disabled="loginLoading">
            <LoaderCircle v-if="loginLoading" :size="17" class="spin" />
            <ShieldCheck v-else :size="17" />
            {{ loginLoading ? '登录中…' : '登录管理后台' }}
          </button>
        </form>

        <div class="login-hint">
          <p>本地默认账号</p>
          <code>admin / admin123</code>
          <span>正式部署上线前，请务必在「账号与安全」中修改默认密码。</span>
        </div>
      </div>
    </main>

    <template v-else>
      <header class="admin-header">
        <div class="admin-header-inner">
          <div class="header-left">
            <RouterLink to="/" class="header-home" title="返回个人主页">
              <ArrowLeft :size="16" />
              <span>返回主页</span>
            </RouterLink>
            <div class="header-title">
              <strong>内容管理</strong>
              <span>{{ username }} · 已登录</span>
            </div>
          </div>

          <div class="header-actions">
            <button
              type="button"
              class="btn btn-ghost btn-sm"
              :disabled="!isDirty || saving"
              @click="resetDraft"
            >
              <RotateCcw :size="15" />
              <span>还原</span>
            </button>
            <button
              type="button"
              class="btn btn-primary btn-sm"
              :disabled="saving || uploading !== null"
              @click="handleSave"
            >
              <LoaderCircle v-if="saving" :size="16" class="spin" />
              <Save v-else :size="16" />
              <span>{{ saving ? '保存中…' : '保存更改' }}</span>
            </button>
            <button type="button" class="btn btn-ghost btn-sm" title="退出登录" @click="handleLogout">
              <LogOut :size="15" />
              <span class="hide-mobile">退出</span>
            </button>
          </div>
        </div>
      </header>

      <main class="admin-main">
        <div v-if="profileState.error" class="alert error banner" role="alert">
          <CircleAlert :size="16" />
          <span>{{ profileState.error }}</span>
        </div>
        <div v-if="isDirty" class="dirty-banner">
          有尚未保存的修改，完成后请点击右上角「保存更改」。
        </div>

        <div class="admin-layout">
          <aside class="admin-sidebar">
            <nav class="tab-nav" aria-label="资料分类">
              <button
                v-for="tab in tabs"
                :key="tab.key"
                type="button"
                class="tab-btn"
                :class="{ 'is-active': activeTab === tab.key }"
                @click="activeTab = tab.key"
              >
                {{ tab.label }}
              </button>
            </nav>
            <div class="sidebar-note">
              <p>数据持久化</p>
              <span>资料保存在 MySQL，文件保存在后端 uploads 目录，刷新页面不会丢失。</span>
            </div>
          </aside>

          <section class="admin-content">
            <div v-if="activeTab === 'basic'" class="tab-panel">
              <header class="panel-head">
                <div>
                  <p class="eyebrow">01 / BASIC</p>
                  <h2>基础资料</h2>
                </div>
                <p>用于首页首屏、导航栏、联系方式和页脚的个人信息。</p>
              </header>

              <div class="panel-card">
                <div class="media-row">
                  <div class="avatar-preview">
                    <img v-if="draft.avatarUrl" :src="draft.avatarUrl" :alt="draft.name || '头像预览'" />
                    <span v-else>{{ draft.initials || 'YN' }}</span>
                  </div>
                  <div class="media-info">
                    <h3>个人头像</h3>
                    <p>支持 JPG、PNG、WebP、GIF，最大 10MB。会显示在导航栏与「关于我」卡片中。</p>
                    <div class="media-actions">
                      <input
                        ref="avatarInput"
                        type="file"
                        class="sr-only"
                        accept="image/jpeg,image/png,image/webp,image/gif"
                        @change="handleUpload('avatar', $event)"
                      />
                      <button
                        type="button"
                        class="btn btn-ghost btn-sm"
                        :disabled="uploading !== null"
                        @click="openAvatarPicker"
                      >
                        <LoaderCircle v-if="uploading === 'avatar'" :size="15" class="spin" />
                        <ImagePlus v-else :size="15" />
                        {{ uploading === 'avatar' ? '上传中…' : '上传头像' }}
                      </button>
                      <button
                        v-if="draft.avatarUrl"
                        type="button"
                        class="btn btn-ghost btn-sm danger"
                        @click="draft.avatarUrl = ''"
                      >
                        <Trash2 :size="15" />
                        移除
                      </button>
                    </div>
                  </div>
                </div>

                <div class="media-row resume-row">
                  <div class="file-icon">
                    <FileText :size="23" />
                  </div>
                  <div class="media-info">
                    <h3>个人简历 PDF</h3>
                    <p>
                      {{
                        draft.resumeUrl
                          ? `当前文件：${draft.resumeUrl}`
                          : '尚未上传简历，首页将隐藏下载简历按钮。'
                      }}
                    </p>
                    <div class="media-actions">
                      <input
                        ref="resumeInput"
                        type="file"
                        class="sr-only"
                        accept="application/pdf,.pdf"
                        @change="handleUpload('resume', $event)"
                      />
                      <button
                        type="button"
                        class="btn btn-ghost btn-sm"
                        :disabled="uploading !== null"
                        @click="openResumePicker"
                      >
                        <LoaderCircle v-if="uploading === 'resume'" :size="15" class="spin" />
                        <Upload v-else :size="15" />
                        {{ uploading === 'resume' ? '上传中…' : '上传 PDF 简历' }}
                      </button>
                      <a
                        v-if="draft.resumeUrl"
                        :href="draft.resumeUrl"
                        target="_blank"
                        rel="noreferrer"
                        class="text-link"
                      >
                        预览当前简历
                      </a>
                    </div>
                  </div>
                </div>
              </div>

              <div class="panel-card">
                <h3 class="card-title">基本信息</h3>
                <div class="form-grid two">
                  <label class="field">
                    <span>姓名 *</span>
                    <input v-model="draft.name" class="input" maxlength="100" />
                  </label>
                  <label class="field">
                    <span>姓名缩写 *</span>
                    <input v-model="draft.initials" class="input" maxlength="16" placeholder="例如 YN" />
                  </label>
                  <label class="field">
                    <span>职位 *</span>
                    <input v-model="draft.role" class="input" maxlength="120" />
                  </label>
                  <label class="field">
                    <span>技术方向</span>
                    <input v-model="draft.focus" class="input" maxlength="160" />
                  </label>
                  <label class="field">
                    <span>求职状态</span>
                    <input v-model="draft.status" class="input" maxlength="120" />
                  </label>
                  <label class="field">
                    <span>所在地区</span>
                    <input v-model="draft.location" class="input" maxlength="120" />
                  </label>
                  <label class="field">
                    <span>联系邮箱</span>
                    <input v-model="draft.email" class="input" type="email" maxlength="160" />
                  </label>
                  <label class="field">
                    <span>GitHub 地址</span>
                    <input v-model="draft.github" class="input" maxlength="300" placeholder="https://github.com/..." />
                  </label>
                </div>

                <label class="field spaced">
                  <span>首页标语</span>
                  <textarea v-model="draft.heroTagline" class="input" rows="3" maxlength="2000" />
                </label>

                <div class="form-grid two spaced">
                  <label class="field">
                    <span>代码卡片底部备注</span>
                    <input v-model="draft.codeNote" class="input" maxlength="200" />
                  </label>
                  <div class="field">
                    <span>代码卡片技术栈（建议 3 项）</span>
                    <TagInput v-model="draft.codeStack" placeholder="输入技术名后按回车" />
                  </div>
                </div>
              </div>

              <div class="panel-card">
                <div class="list-head">
                  <div>
                    <h3 class="card-title">首屏数据亮点</h3>
                    <p>展示在首页姓名下方的数据卡片。</p>
                  </div>
                  <button
                    type="button"
                    class="btn btn-ghost btn-sm"
                    @click="draft.heroStats.push({ value: '', label: '' })"
                  >
                    <Plus :size="15" />
                    添加一项
                  </button>
                </div>
                <div v-if="draft.heroStats.length" class="repeat-list">
                  <div v-for="(stat, index) in draft.heroStats" :key="index" class="repeat-row stat-row">
                    <input v-model="stat.value" class="input" maxlength="60" placeholder="3+" aria-label="数据值" />
                    <input v-model="stat.label" class="input" maxlength="120" placeholder="年开发经验" aria-label="数据说明" />
                    <button
                      type="button"
                      class="icon-delete"
                      aria-label="删除这项数据"
                      @click="draft.heroStats.splice(index, 1)"
                    >
                      <Trash2 :size="15" />
                    </button>
                  </div>
                </div>
                <div v-else class="empty-state">还没有数据亮点，点击右上角添加。</div>
              </div>
            </div>

            <div v-else-if="activeTab === 'about'" class="tab-panel">
              <header class="panel-head">
                <div>
                  <p class="eyebrow">02 / ABOUT</p>
                  <h2>关于我</h2>
                </div>
                <p>包含个人介绍段落、优势亮点与右侧资料卡信息。</p>
              </header>

              <div class="panel-card">
                <div class="list-head">
                  <div>
                    <h3 class="card-title">介绍段落</h3>
                    <p>每个段落会依次显示在「关于我」正文区域。</p>
                  </div>
                  <button
                    type="button"
                    class="btn btn-ghost btn-sm"
                    @click="draft.about.paragraphs.push('')"
                  >
                    <Plus :size="15" />
                    添加段落
                  </button>
                </div>
                <div class="repeat-list">
                  <div
                    v-for="index in draft.about.paragraphs.length"
                    :key="index"
                    class="repeat-row stack-row"
                  >
                    <textarea
                      v-model="draft.about.paragraphs[index - 1]"
                      class="input"
                      rows="3"
                      placeholder="写一段自我介绍…"
                      aria-label="介绍段落"
                    />
                    <button
                      type="button"
                      class="icon-delete"
                      aria-label="删除段落"
                      @click="draft.about.paragraphs.splice(index - 1, 1)"
                    >
                      <Trash2 :size="15" />
                    </button>
                  </div>
                </div>
              </div>

              <div class="panel-card">
                <div class="list-head">
                  <div>
                    <h3 class="card-title">优势亮点</h3>
                    <p>最多建议 3 项，会显示为带图标的小卡片。</p>
                  </div>
                  <button
                    type="button"
                    class="btn btn-ghost btn-sm"
                    @click="draft.about.highlights.push({ title: '', description: '' })"
                  >
                    <Plus :size="15" />
                    添加亮点
                  </button>
                </div>
                <div class="repeat-list">
                  <div
                    v-for="(highlight, index) in draft.about.highlights"
                    :key="index"
                    class="item-card compact"
                  >
                    <div class="inline-head">
                      <strong>亮点 {{ index + 1 }}</strong>
                      <button
                        type="button"
                        class="icon-delete"
                        aria-label="删除亮点"
                        @click="draft.about.highlights.splice(index, 1)"
                      >
                        <Trash2 :size="15" />
                      </button>
                    </div>
                    <div class="form-grid two">
                      <label class="field">
                        <span>标题</span>
                        <input v-model="highlight.title" class="input" maxlength="120" />
                      </label>
                      <label class="field">
                        <span>描述</span>
                        <input v-model="highlight.description" class="input" maxlength="500" />
                      </label>
                    </div>
                  </div>
                </div>
              </div>

              <div class="panel-card">
                <div class="list-head">
                  <div>
                    <h3 class="card-title">资料卡信息</h3>
                    <p>显示在「关于我」右侧资料卡中的键值信息。</p>
                  </div>
                  <button
                    type="button"
                    class="btn btn-ghost btn-sm"
                    @click="draft.about.facts.push({ label: '', value: '' })"
                  >
                    <Plus :size="15" />
                    添加一项
                  </button>
                </div>
                <div class="repeat-list">
                  <div
                    v-for="(fact, index) in draft.about.facts"
                    :key="index"
                    class="repeat-row stat-row"
                  >
                    <input v-model="fact.label" class="input" maxlength="80" placeholder="标签，如 所在城市" aria-label="资料标签" />
                    <input v-model="fact.value" class="input" maxlength="300" placeholder="内容" aria-label="资料内容" />
                    <button
                      type="button"
                      class="icon-delete"
                      aria-label="删除资料项"
                      @click="draft.about.facts.splice(index, 1)"
                    >
                      <Trash2 :size="15" />
                    </button>
                  </div>
                </div>
              </div>
            </div>

            <div v-else-if="activeTab === 'skills'" class="tab-panel">
              <header class="panel-head">
                <div>
                  <p class="eyebrow">03 / SKILLS</p>
                  <h2>专业技能</h2>
                </div>
                <button type="button" class="btn btn-primary btn-sm" @click="addSkill">
                  <Plus :size="15" />
                  新增技能组
                </button>
              </header>

              <div v-if="draft.skills.length === 0" class="empty-state panel-card">
                还没有技能组，点击右上角「新增技能组」开始添加。
              </div>

              <div v-for="(group, index) in draft.skills" :key="index" class="item-card">
                <div class="item-card-head">
                  <div class="item-heading">
                    <span class="item-number">{{ String(index + 1).padStart(2, '0') }}</span>
                    <h3>{{ group.title || '未命名技能组' }}</h3>
                  </div>
                  <button
                    type="button"
                    class="icon-delete"
                    aria-label="删除技能组"
                    @click="draft.skills.splice(index, 1)"
                  >
                    <Trash2 :size="15" />
                  </button>
                </div>

                <div class="form-grid two">
                  <label class="field">
                    <span>图标</span>
                    <select class="input" :value="group.icon" @change="setSkillIcon(group, $event)">
                      <option value="server">后端 / 服务器</option>
                      <option value="layout">前端 / 布局</option>
                      <option value="database">数据库</option>
                      <option value="tools">工具 / 运维</option>
                    </select>
                  </label>
                  <label class="field">
                    <span>标题</span>
                    <input v-model="group.title" class="input" maxlength="120" placeholder="例如 后端开发" />
                  </label>
                </div>

                <label class="field spaced">
                  <span>描述</span>
                  <textarea v-model="group.description" class="input" rows="2" maxlength="500" />
                </label>

                <div class="field spaced">
                  <span>技能标签</span>
                  <TagInput v-model="group.items" placeholder="输入技能名后按回车" />
                </div>
              </div>
            </div>            <div v-else-if="activeTab === 'projects'" class="tab-panel">
              <header class="panel-head">
                <div>
                  <p class="eyebrow">04 / PROJECTS</p>
                  <h2>项目作品</h2>
                </div>
                <button type="button" class="btn btn-primary btn-sm" @click="addProject">
                  <Plus :size="15" />
                  新增项目
                </button>
              </header>

              <div class="tip-banner">
                勾选「首页精选」的项目会显示为首页大卡片，建议只保留一个精选项目，其余项目显示在下方网格中。
              </div>

              <div v-if="draft.projects.length === 0" class="empty-state panel-card">
                还没有项目，点击右上角「新增项目」开始添加。
              </div>

              <div v-for="(project, index) in draft.projects" :key="index" class="item-card">
                <div class="item-card-head">
                  <div class="item-heading">
                    <span class="item-number">{{ project.index || String(index + 1).padStart(2, '0') }}</span>
                    <div>
                      <h3>{{ project.title || '未命名项目' }}</h3>
                      <p>{{ project.featured ? '首页精选项目' : '普通项目卡片' }}</p>
                    </div>
                  </div>
                  <div class="item-actions">
                    <label class="toggle-label">
                      <input v-model="project.featured" type="checkbox" />
                      首页精选
                    </label>
                    <button
                      type="button"
                      class="icon-delete"
                      aria-label="删除项目"
                      @click="draft.projects.splice(index, 1)"
                    >
                      <Trash2 :size="15" />
                    </button>
                  </div>
                </div>

                <div class="form-grid two">
                  <label class="field">
                    <span>项目序号</span>
                    <input v-model="project.index" class="input" maxlength="16" placeholder="01" />
                  </label>
                  <label class="field">
                    <span>展示色调</span>
                    <select class="input" :value="project.tone" @change="setProjectTone(project, $event)">
                      <option value="cyan">青色 Cyan</option>
                      <option value="violet">紫色 Violet</option>
                      <option value="emerald">绿色 Emerald</option>
                    </select>
                  </label>
                </div>

                <div class="form-grid two spaced">
                  <label class="field">
                    <span>项目名称</span>
                    <input v-model="project.title" class="input" maxlength="120" placeholder="例如 分布式任务调度平台" />
                  </label>
                  <label class="field">
                    <span>项目副标题</span>
                    <input v-model="project.subtitle" class="input" maxlength="200" placeholder="一句话说明项目定位" />
                  </label>
                </div>

                <label class="field spaced">
                  <span>项目描述</span>
                  <textarea
                    v-model="project.description"
                    class="input"
                    rows="3"
                    maxlength="2000"
                    placeholder="介绍项目背景、你的职责与最终成果…"
                  />
                </label>

                <div class="list-head sub-head">
                  <div>
                    <h4>项目亮点</h4>
                    <p>每一条会以勾选列表的形式展示。</p>
                  </div>
                  <button
                    type="button"
                    class="btn btn-ghost btn-sm"
                    @click="project.highlights.push('')"
                  >
                    <Plus :size="14" />
                    添加亮点
                  </button>
                </div>
                <div v-if="project.highlights.length" class="repeat-list tight">
                  <div
                    v-for="highlightIndex in project.highlights.length"
                    :key="highlightIndex"
                    class="repeat-row stack-row"
                  >
                    <input
                      v-model="project.highlights[highlightIndex - 1]"
                      class="input"
                      placeholder="例如：通过缓存与异步化优化接口响应速度"
                      aria-label="项目亮点"
                    />
                    <button
                      type="button"
                      class="icon-delete"
                      aria-label="删除项目亮点"
                      @click="project.highlights.splice(highlightIndex - 1, 1)"
                    >
                      <Trash2 :size="15" />
                    </button>
                  </div>
                </div>

                <div class="field spaced">
                  <span>技术栈标签</span>
                  <TagInput v-model="project.tech" placeholder="输入技术名后按回车" />
                </div>

                <div class="list-head sub-head">
                  <div>
                    <h4>项目链接</h4>
                    <p>可配置源码仓库、在线演示或其他外部链接。</p>
                  </div>
                  <button
                    type="button"
                    class="btn btn-ghost btn-sm"
                    @click="addProjectLink(project)"
                  >
                    <Plus :size="14" />
                    添加链接
                  </button>
                </div>
                <div v-if="project.links.length" class="repeat-list tight">
                  <div
                    v-for="(link, linkIndex) in project.links"
                    :key="linkIndex"
                    class="repeat-row link-row"
                  >
                    <input
                      v-model="link.label"
                      class="input"
                      maxlength="100"
                      placeholder="按钮名称"
                      aria-label="链接名称"
                    />
                    <input
                      v-model="link.url"
                      class="input"
                      maxlength="500"
                      placeholder="https://..."
                      aria-label="链接地址"
                    />
                    <select
                      class="input"
                      :value="link.type"
                      aria-label="链接类型"
                      @change="setLinkType(link, $event)"
                    >
                      <option value="code">源码</option>
                      <option value="demo">演示</option>
                    </select>
                    <button
                      type="button"
                      class="icon-delete"
                      aria-label="删除链接"
                      @click="project.links.splice(linkIndex, 1)"
                    >
                      <Trash2 :size="15" />
                    </button>
                  </div>
                </div>
                <div v-else class="empty-state compact">还没有链接，点击「添加链接」配置源码或演示地址。</div>
              </div>
            </div>

            <div v-else-if="activeTab === 'timeline'" class="tab-panel">
              <header class="panel-head">
                <div>
                  <p class="eyebrow">05 / JOURNEY</p>
                  <h2>经历时间线</h2>
                </div>
                <button type="button" class="btn btn-primary btn-sm" @click="addTimeline">
                  <Plus :size="15" />
                  新增经历
                </button>
              </header>

              <div v-if="draft.timeline.length === 0" class="empty-state panel-card">
                还没有经历内容，点击右上角「新增经历」开始添加。
              </div>

              <div v-for="(item, index) in draft.timeline" :key="index" class="item-card">
                <div class="item-card-head">
                  <div class="item-heading">
                    <span class="item-number">{{ String(index + 1).padStart(2, '0') }}</span>
                    <div>
                      <h3>{{ item.title || '未命名经历' }}</h3>
                      <p>{{ item.period || '时间待填写' }}</p>
                    </div>
                  </div>
                  <button
                    type="button"
                    class="icon-delete"
                    aria-label="删除经历"
                    @click="draft.timeline.splice(index, 1)"
                  >
                    <Trash2 :size="15" />
                  </button>
                </div>

                <div class="form-grid two">
                  <label class="field">
                    <span>时间段</span>
                    <input v-model="item.period" class="input" maxlength="80" placeholder="2024 — 至今" />
                  </label>
                  <label class="field">
                    <span>职位 / 学历</span>
                    <input v-model="item.title" class="input" maxlength="120" placeholder="软件开发工程师" />
                  </label>
                </div>

                <label class="field spaced">
                  <span>公司 / 学校</span>
                  <input v-model="item.org" class="input" maxlength="160" placeholder="公司或学校名称" />
                </label>

                <label class="field spaced">
                  <span>经历描述</span>
                  <textarea
                    v-model="item.description"
                    class="input"
                    rows="3"
                    maxlength="2000"
                    placeholder="负责的工作、取得的成果与成长…"
                  />
                </label>

                <div class="field spaced">
                  <span>标签</span>
                  <TagInput v-model="item.tags" placeholder="输入标签后按回车" />
                </div>
              </div>
            </div>

            <div v-else class="tab-panel">
              <header class="panel-head">
                <div>
                  <p class="eyebrow">06 / SECURITY</p>
                  <h2>账号与安全</h2>
                </div>
                <p>管理管理员密码与上线前的安全配置。</p>
              </header>

              <div class="info-panel">
                <div class="info-icon">
                  <LockKeyhole :size="21" />
                </div>
                <div>
                  <h3>当前管理员：{{ username }}</h3>
                  <p>登录状态通过 JWT 保存在浏览器 localStorage 中，有效期 12 小时。退出后需要重新登录。</p>
                </div>
              </div>

              <form class="panel-card password-card" @submit.prevent="handleChangePassword">
                <h3 class="card-title">修改登录密码</h3>
                <p class="card-desc">新密码长度至少 6 位。修改后当前登录不会立即失效，下次登录请使用新密码。</p>

                <div class="form-grid two">
                  <label class="field">
                    <span>当前密码</span>
                    <input
                      v-model="passwordForm.currentPassword"
                      class="input"
                      type="password"
                      autocomplete="current-password"
                    />
                  </label>
                  <label class="field">
                    <span>新密码</span>
                    <input
                      v-model="passwordForm.newPassword"
                      class="input"
                      type="password"
                      autocomplete="new-password"
                      placeholder="至少 6 位"
                    />
                  </label>
                </div>

                <label class="field spaced">
                  <span>确认新密码</span>
                  <input
                    v-model="passwordForm.confirmPassword"
                    class="input"
                    type="password"
                    autocomplete="new-password"
                  />
                </label>

                <p v-if="passwordError" class="alert error spaced" role="alert">
                  <CircleAlert :size="16" />
                  <span>{{ passwordError }}</span>
                </p>
                <p v-if="passwordSuccess" class="alert success spaced" role="status">
                  <Check :size="16" />
                  <span>{{ passwordSuccess }}</span>
                </p>

                <div class="form-actions">
                  <button type="submit" class="btn btn-primary btn-sm" :disabled="passwordLoading">
                    <LoaderCircle v-if="passwordLoading" :size="15" class="spin" />
                    <LockKeyhole v-else :size="15" />
                    {{ passwordLoading ? '提交中…' : '确认修改密码' }}
                  </button>
                </div>
              </form>

              <div class="panel-card">
                <h3 class="card-title">上线前安全检查</h3>
                <ul class="safety-list">
                  <li>修改本地默认管理员密码 <code>admin123</code>。</li>
                  <li>通过环境变量设置 <code>JWT_SECRET</code> 与 <code>DB_PASSWORD</code>，不要使用默认值。</li>
                  <li>部署时启用 HTTPS，并定期备份 MySQL 数据库和 <code>backend/uploads</code> 上传目录。</li>
                  <li>在本机或中国大陆服务器上线域名时，按服务商要求完成 ICP 备案（网站备案）。</li>
                </ul>
              </div>
            </div>
          </section>
        </div>
      </main>

      <Transition name="toast">
        <div v-if="notice.message" class="toast" :class="notice.type" role="status">
          <component :is="notice.type === 'success' ? Check : CircleAlert" :size="17" />
          <span>{{ notice.message }}</span>
          <button type="button" class="toast-close" aria-label="关闭提示" @click="notice.message = ''">×</button>
        </div>
      </Transition>
    </template>
  </div>
</template>

<style scoped>
.admin-shell {
  position: relative;
  min-height: 100vh;
  overflow-x: clip;
  background: #05070f;
  color: #e2e8f0;
}

.admin-aurora {
  position: fixed;
  inset: 0;
  z-index: 0;
  background:
    radial-gradient(620px circle at 12% 8%, rgba(34, 211, 238, 0.13), transparent 60%),
    radial-gradient(700px circle at 88% 14%, rgba(129, 140, 248, 0.13), transparent 62%);
  pointer-events: none;
}

.admin-center {
  position: relative;
  z-index: 1;
  display: flex;
  min-height: 100vh;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0.85rem;
  color: #94a3b8;
  font-size: 0.9rem;
}

.login-wrap {
  position: relative;
  z-index: 1;
  display: grid;
  min-height: 100vh;
  place-items: center;
  padding: 2rem 1.5rem;
}

.login-card {
  width: min(100%, 440px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 1.5rem;
  padding: 2rem;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.9), rgba(8, 12, 24, 0.95));
  box-shadow: 0 40px 100px -45px rgba(34, 211, 238, 0.42);
  -webkit-backdrop-filter: blur(18px);
  backdrop-filter: blur(18px);
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  margin-bottom: 1.5rem;
  font-size: 0.8rem;
  color: #94a3b8;
  transition: color 0.2s ease;
}

.back-link:hover {
  color: #67e8f9;
}

.login-badge {
  display: flex;
  width: 3.5rem;
  height: 3.5rem;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(34, 211, 238, 0.3);
  border-radius: 1rem;
  background: linear-gradient(135deg, rgba(34, 211, 238, 0.16), rgba(129, 140, 248, 0.2));
  box-shadow: 0 0 30px -10px rgba(34, 211, 238, 0.8);
  color: #67e8f9;
}

.eyebrow {
  margin: 0;
  font-family: var(--font-mono);
  font-size: 0.64rem;
  letter-spacing: 0.28em;
  color: #67e8f9;
  opacity: 0.82;
}

.login-card .eyebrow {
  margin-top: 1.2rem;
}

.login-card h1 {
  margin: 0.45rem 0 0;
  font-size: 1.7rem;
  font-weight: 700;
  color: #f8fafc;
}

.login-desc {
  margin: 0.65rem 0 0;
  font-size: 0.86rem;
  line-height: 1.7;
  color: #94a3b8;
}

.form-stack {
  display: grid;
  gap: 1rem;
  margin-top: 1.5rem;
}

.login-hint {
  margin-top: 1.35rem;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 0.85rem;
  padding: 0.9rem 1rem;
  background: rgba(255, 255, 255, 0.025);
  font-size: 0.76rem;
  color: #64748b;
}

.login-hint p {
  margin: 0 0 0.35rem;
  color: #94a3b8;
}

.login-hint code {
  font-family: var(--font-mono);
  font-size: 0.82rem;
  color: #a5f3fc;
}

.login-hint span {
  display: block;
  margin-top: 0.4rem;
  line-height: 1.55;
}

.admin-header {
  position: sticky;
  top: 0;
  z-index: 40;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  background: rgba(5, 7, 15, 0.86);
  -webkit-backdrop-filter: blur(18px);
  backdrop-filter: blur(18px);
}

.admin-header-inner {
  display: flex;
  max-width: 1240px;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  margin-inline: auto;
  padding: 0.85rem 1.5rem;
}

.header-left {
  display: flex;
  min-width: 0;
  align-items: center;
  gap: 1rem;
}

.header-home {
  display: inline-flex;
  flex-shrink: 0;
  align-items: center;
  gap: 0.4rem;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 0.7rem;
  padding: 0.55rem 0.75rem;
  background: rgba(255, 255, 255, 0.03);
  font-size: 0.8rem;
  color: #cbd5e1;
  transition: color 0.2s ease, border-color 0.2s ease, background 0.2s ease;
}

.header-home:hover {
  border-color: rgba(34, 211, 238, 0.4);
  background: rgba(34, 211, 238, 0.08);
  color: #a5f3fc;
}

.header-title {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 0.15rem;
}

.header-title strong {
  font-size: 0.92rem;
  color: #f1f5f9;
}

.header-title span {
  font-size: 0.72rem;
  color: #64748b;
}

.header-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: flex-end;
  gap: 0.5rem;
}

.btn-sm {
  border-radius: 0.7rem;
  padding: 0.6rem 0.85rem;
  font-size: 0.8rem;
}

.btn:disabled {
  opacity: 0.5;
  box-shadow: none;
  cursor: not-allowed;
  transform: none;
}

.btn.danger {
  color: #fda4af;
}

.btn.danger:hover {
  border-color: rgba(251, 113, 133, 0.45);
  background: rgba(251, 113, 133, 0.08);
  color: #fecdd3;
}

.admin-main {
  position: relative;
  z-index: 1;
  max-width: 1240px;
  margin-inline: auto;
  padding: 2rem 1.5rem 4rem;
}

.banner {
  margin-bottom: 1rem;
}

.dirty-banner,
.tip-banner {
  border-radius: 0.85rem;
  padding: 0.8rem 1rem;
  font-size: 0.8rem;
  line-height: 1.6;
}

.dirty-banner {
  margin-bottom: 1rem;
  border: 1px solid rgba(251, 191, 36, 0.24);
  background: rgba(251, 191, 36, 0.07);
  color: #fde68a;
}

.tip-banner {
  margin-bottom: 1rem;
  border: 1px solid rgba(34, 211, 238, 0.2);
  background: rgba(34, 211, 238, 0.06);
  color: #a5f3fc;
}

.admin-layout {
  display: grid;
  grid-template-columns: 220px minmax(0, 1fr);
  align-items: start;
  gap: 1.75rem;
}

.admin-sidebar {
  position: sticky;
  top: 5.25rem;
  display: grid;
  gap: 1rem;
}

.tab-nav {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 1rem;
  padding: 0.45rem;
  background: rgba(10, 16, 31, 0.78);
}

.tab-btn {
  border: 0;
  border-radius: 0.65rem;
  padding: 0.72rem 0.85rem;
  background: transparent;
  color: #94a3b8;
  font-size: 0.85rem;
  text-align: left;
  cursor: pointer;
  transition: color 0.2s ease, background 0.2s ease, box-shadow 0.2s ease;
}

.tab-btn:hover {
  background: rgba(255, 255, 255, 0.04);
  color: #e2e8f0;
}

.tab-btn.is-active {
  background: linear-gradient(100deg, rgba(34, 211, 238, 0.16), rgba(129, 140, 248, 0.14));
  box-shadow: inset 0 0 0 1px rgba(34, 211, 238, 0.25);
  color: #ecfeff;
}

.sidebar-note {
  border: 1px solid rgba(255, 255, 255, 0.07);
  border-radius: 0.9rem;
  padding: 0.85rem;
  background: rgba(255, 255, 255, 0.02);
  font-size: 0.74rem;
  line-height: 1.65;
  color: #64748b;
}

.sidebar-note p {
  margin: 0 0 0.25rem;
  color: #94a3b8;
  font-weight: 600;
}

.admin-content {
  min-width: 0;
}

.panel-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 2rem;
  margin-bottom: 1.25rem;
}

.panel-head h2 {
  margin: 0.3rem 0 0;
  font-size: 1.55rem;
  font-weight: 700;
  color: #f8fafc;
}

.panel-head > p {
  max-width: 340px;
  margin: 0;
  font-size: 0.8rem;
  line-height: 1.55;
  color: #64748b;
  text-align: right;
}

.panel-card {
  margin-bottom: 1.1rem;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 1rem;
  padding: 1.4rem;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.62), rgba(8, 12, 24, 0.78));
}

.card-title {
  margin: 0;
  font-size: 0.98rem;
  font-weight: 600;
  color: #f1f5f9;
}

.card-desc {
  margin: 0.45rem 0 1rem;
  font-size: 0.78rem;
  line-height: 1.65;
  color: #64748b;
}

.media-row {
  display: flex;
  align-items: center;
  gap: 1.25rem;
}

.media-row + .media-row {
  margin-top: 1.1rem;
  border-top: 1px solid rgba(255, 255, 255, 0.07);
  padding-top: 1.1rem;
}

.avatar-preview {
  display: flex;
  width: 5.25rem;
  height: 5.25rem;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border: 1px solid rgba(34, 211, 238, 0.32);
  border-radius: 1rem;
  background: linear-gradient(135deg, rgba(34, 211, 238, 0.18), rgba(129, 140, 248, 0.22));
  font-family: var(--font-mono);
  font-size: 1.25rem;
  font-weight: 700;
  color: #a5f3fc;
}

.avatar-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.file-icon {
  display: flex;
  width: 5.25rem;
  height: 4rem;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(129, 140, 248, 0.28);
  border-radius: 1rem;
  background: rgba(129, 140, 248, 0.1);
  color: #c7d2fe;
}

.media-info {
  min-width: 0;
  flex: 1;
}

.media-info h3 {
  margin: 0;
  font-size: 0.95rem;
  font-weight: 600;
  color: #f1f5f9;
}

.media-info p {
  margin: 0.35rem 0 0;
  font-size: 0.78rem;
  line-height: 1.6;
  color: #64748b;
  word-break: break-all;
}

.media-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.55rem;
  margin-top: 0.85rem;
}

.text-link {
  font-size: 0.78rem;
  color: #67e8f9;
}

.text-link:hover {
  text-decoration: underline;
}

.form-grid {
  display: grid;
  gap: 1rem;
}

.form-grid.two {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.spaced {
  margin-top: 1rem;
}

.field {
  display: grid;
  gap: 0.42rem;
}

.field > span:first-child {
  font-size: 0.78rem;
  font-weight: 500;
  color: #94a3b8;
}

.input {
  width: 100%;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 0.75rem;
  padding: 0.7rem 0.85rem;
  background: rgba(5, 7, 15, 0.76);
  color: #e2e8f0;
  font: inherit;
  font-size: 0.86rem;
  line-height: 1.5;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.input::placeholder {
  color: #475569;
}

.input:focus {
  border-color: rgba(34, 211, 238, 0.55);
  outline: none;
  box-shadow: 0 0 0 3px rgba(34, 211, 238, 0.08);
}

textarea.input {
  min-height: 4.8rem;
  resize: vertical;
}

select.input {
  cursor: pointer;
}

select.input option {
  background: #0b1220;
  color: #e2e8f0;
}

.input-group {
  position: relative;
  display: block;
}

.input-group .input {
  padding-right: 2.75rem;
}

.input-action {
  position: absolute;
  top: 50%;
  right: 0.55rem;
  display: inline-flex;
  width: 2rem;
  height: 2rem;
  align-items: center;
  justify-content: center;
  border: 0;
  border-radius: 0.55rem;
  background: transparent;
  color: #64748b;
  cursor: pointer;
  transform: translateY(-50%);
}

.input-action:hover {
  background: rgba(255, 255, 255, 0.06);
  color: #a5f3fc;
}

.alert {
  display: flex;
  align-items: flex-start;
  gap: 0.55rem;
  border-radius: 0.75rem;
  padding: 0.7rem 0.85rem;
  font-size: 0.8rem;
  line-height: 1.5;
}

.alert svg {
  flex-shrink: 0;
  margin-top: 0.1rem;
}

.alert.error {
  border: 1px solid rgba(251, 113, 133, 0.28);
  background: rgba(251, 113, 133, 0.08);
  color: #fecdd3;
}

.alert.success {
  border: 1px solid rgba(52, 211, 153, 0.28);
  background: rgba(52, 211, 153, 0.08);
  color: #a7f3d0;
}

.list-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1rem;
}

.list-head h4 {
  margin: 0;
  font-size: 0.9rem;
  font-weight: 600;
  color: #e2e8f0;
}

.list-head p {
  margin: 0.3rem 0 0;
  font-size: 0.76rem;
  color: #64748b;
}

.list-head.sub-head {
  margin-top: 1.1rem;
  margin-bottom: 0.65rem;
}

.repeat-list {
  display: grid;
  gap: 0.65rem;
}

.repeat-list.tight {
  gap: 0.5rem;
}

.repeat-row {
  display: grid;
  align-items: center;
  gap: 0.65rem;
}

.stat-row {
  grid-template-columns: minmax(90px, 0.55fr) minmax(0, 1fr) auto;
}

.stack-row {
  grid-template-columns: minmax(0, 1fr) auto;
  align-items: start;
}

.link-row {
  grid-template-columns: minmax(120px, 0.8fr) minmax(180px, 1.3fr) 108px auto;
}

.icon-delete {
  display: inline-flex;
  width: 2.35rem;
  height: 2.35rem;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(251, 113, 133, 0.2);
  border-radius: 0.7rem;
  background: rgba(251, 113, 133, 0.05);
  color: #fda4af;
  cursor: pointer;
  transition: border-color 0.2s ease, background 0.2s ease, color 0.2s ease;
}

.icon-delete:hover {
  border-color: rgba(251, 113, 133, 0.45);
  background: rgba(251, 113, 133, 0.12);
  color: #fecdd3;
}

.item-card {
  margin-bottom: 1rem;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 1rem;
  padding: 1.3rem;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.64), rgba(8, 12, 24, 0.8));
}

.item-card.compact {
  margin-bottom: 0;
  padding: 1rem;
}

.item-card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1rem;
}

.item-heading {
  display: flex;
  min-width: 0;
  align-items: center;
  gap: 0.75rem;
}

.item-heading h3 {
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
  color: #f1f5f9;
}

.item-heading p {
  margin: 0.2rem 0 0;
  font-size: 0.74rem;
  color: #64748b;
}

.item-number {
  display: inline-flex;
  height: 2.25rem;
  min-width: 2.25rem;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(34, 211, 238, 0.24);
  border-radius: 0.65rem;
  background: rgba(34, 211, 238, 0.07);
  font-family: var(--font-mono);
  font-size: 0.72rem;
  color: #67e8f9;
}

.item-actions {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.toggle-label {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  font-size: 0.78rem;
  color: #cbd5e1;
  cursor: pointer;
  white-space: nowrap;
}

.toggle-label input {
  width: 1rem;
  height: 1rem;
  accent-color: #22d3ee;
}

.inline-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 0.75rem;
}

.inline-head strong {
  font-size: 0.82rem;
  color: #94a3b8;
}

.empty-state {
  border: 1px dashed rgba(255, 255, 255, 0.12);
  border-radius: 0.9rem;
  padding: 1.25rem;
  font-size: 0.82rem;
  color: #64748b;
  text-align: center;
}

.empty-state.compact {
  margin-top: 0.65rem;
  padding: 0.85rem;
  font-size: 0.76rem;
}

.info-panel {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  margin-bottom: 1.1rem;
  border: 1px solid rgba(34, 211, 238, 0.18);
  border-radius: 1rem;
  padding: 1.25rem;
  background: rgba(34, 211, 238, 0.05);
}

.info-icon {
  display: flex;
  width: 2.75rem;
  height: 2.75rem;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  border-radius: 0.8rem;
  background: rgba(34, 211, 238, 0.1);
  color: #67e8f9;
}

.info-panel h3 {
  margin: 0.15rem 0 0;
  font-size: 0.95rem;
  color: #f1f5f9;
}

.info-panel p {
  margin: 0.35rem 0 0;
  font-size: 0.8rem;
  line-height: 1.65;
  color: #94a3b8;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 1.1rem;
}

.safety-list {
  display: grid;
  gap: 0.65rem;
  margin: 0.9rem 0 0;
  padding: 0;
  list-style: none;
}

.safety-list li {
  position: relative;
  padding-left: 1rem;
  font-size: 0.8rem;
  line-height: 1.65;
  color: #94a3b8;
}

.safety-list li::before {
  content: '';
  position: absolute;
  top: 0.62rem;
  left: 0;
  width: 0.35rem;
  height: 0.35rem;
  border-radius: 999px;
  background: #22d3ee;
  box-shadow: 0 0 8px rgba(34, 211, 238, 0.8);
}

.safety-list code {
  border-radius: 0.35rem;
  padding: 0.1rem 0.35rem;
  background: rgba(255, 255, 255, 0.06);
  font-family: var(--font-mono);
  font-size: 0.74rem;
  color: #a5f3fc;
}

.toast {
  position: fixed;
  right: 1.5rem;
  bottom: 1.5rem;
  z-index: 80;
  display: flex;
  max-width: 460px;
  align-items: flex-start;
  gap: 0.6rem;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 0.9rem;
  padding: 0.85rem 0.95rem;
  background: rgba(10, 16, 31, 0.95);
  box-shadow: 0 24px 60px -20px rgba(0, 0, 0, 0.8);
  font-size: 0.82rem;
  line-height: 1.55;
  -webkit-backdrop-filter: blur(14px);
  backdrop-filter: blur(14px);
}

.toast svg {
  flex-shrink: 0;
  margin-top: 0.12rem;
}

.toast.success {
  border-color: rgba(52, 211, 153, 0.35);
  color: #a7f3d0;
}

.toast.error {
  border-color: rgba(251, 113, 133, 0.35);
  color: #fecdd3;
}

.toast-close {
  margin-left: auto;
  border: 0;
  padding: 0 0.15rem;
  background: transparent;
  color: currentColor;
  font-size: 1.1rem;
  line-height: 1;
  opacity: 0.6;
  cursor: pointer;
}

.toast-close:hover {
  opacity: 1;
}

.toast-enter-active,
.toast-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}

.toast-enter-from,
.toast-leave-to {
  opacity: 0;
  transform: translateY(12px);
}

.spin {
  animation: adminSpin 0.9s linear infinite;
}

@keyframes adminSpin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 900px) {
  .admin-layout {
    grid-template-columns: minmax(0, 1fr);
  }

  .admin-sidebar {
    position: static;
  }

  .tab-nav {
    flex-direction: row;
    overflow-x: auto;
    padding: 0.35rem;
  }

  .tab-btn {
    flex: 0 0 auto;
    padding: 0.62rem 0.85rem;
    text-align: center;
    white-space: nowrap;
  }

  .sidebar-note {
    display: none;
  }
}

@media (max-width: 680px) {
  .admin-header-inner {
    padding: 0.75rem 1rem;
  }

  .header-home span,
  .header-title,
  .hide-mobile {
    display: none;
  }

  .admin-main {
    padding: 1.25rem 1rem 3rem;
  }

  .panel-head {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.45rem;
  }

  .panel-head > p {
    max-width: none;
    text-align: left;
  }

  .form-grid.two {
    grid-template-columns: minmax(0, 1fr);
  }

  .media-row {
    align-items: flex-start;
  }

  .avatar-preview {
    width: 4.5rem;
    height: 4.5rem;
  }

  .file-icon {
    width: 4rem;
    height: 3.5rem;
  }

  .repeat-row.stat-row,
  .repeat-row.link-row {
    grid-template-columns: minmax(0, 1fr);
  }

  .repeat-row .icon-delete {
    justify-self: end;
  }

  .repeat-row.stack-row {
    grid-template-columns: minmax(0, 1fr) auto;
  }

  .item-card-head,
  .list-head {
    flex-wrap: wrap;
  }

  .toast {
    right: 1rem;
    bottom: 1rem;
    left: 1rem;
    max-width: none;
  }
}

@media (max-width: 430px) {
  .login-card {
    padding: 1.4rem;
  }

  .header-actions {
    gap: 0.35rem;
  }

  .btn-sm {
    padding: 0.55rem 0.68rem;
  }
}
</style>
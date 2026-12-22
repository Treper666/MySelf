export type Tone = 'cyan' | 'violet' | 'emerald'
export type SkillIcon = 'server' | 'layout' | 'database' | 'tools'

export interface HeroStat {
  value: string
  label: string
}

export interface AboutHighlight {
  title: string
  description: string
}

export interface AboutFact {
  label: string
  value: string
}

export interface SkillGroup {
  icon: SkillIcon
  title: string
  description: string
  items: string[]
}

export interface ProjectLink {
  label: string
  url: string
  type: 'code' | 'demo'
}

export interface Project {
  index: string
  title: string
  subtitle: string
  description: string
  highlights: string[]
  tech: string[]
  links: ProjectLink[]
  tone: Tone
  featured?: boolean
}

export interface TimelineItem {
  period: string
  title: string
  org: string
  description: string
  tags: string[]
}

export interface Profile {
  name: string
  initials: string
  role: string
  focus: string
  status: string
  location: string
  email: string
  github: string
  resumeUrl: string
  avatarUrl: string
  heroTagline: string
  heroStats: HeroStat[]
  about: {
    paragraphs: string[]
    highlights: AboutHighlight[]
    facts: AboutFact[]
  }
  skills: SkillGroup[]
  projects: Project[]
  timeline: TimelineItem[]
  codeStack: string[]
  codeNote: string
}

export const profile: Profile = {
  name: '你的名字',
  initials: 'YN',
  role: '软件开发工程师',
  focus: 'Java 后端 · 全栈开发',
  status: '开放新的工作机会',
  location: '中国 · 可远程',
  email: 'you@example.com',
  github: 'https://github.com/Treper666',
  resumeUrl: '/resume.pdf',
  avatarUrl: '',
  heroTagline:
    '专注于构建可靠、优雅且真正解决问题的软件产品。擅长从业务出发梳理复杂需求，用清晰的架构与代码把想法落地。',
  heroStats: [
    { value: '3+', label: '年开发经验' },
    { value: '10+', label: '完整项目' },
    { value: '100%', label: '交付热情' },
  ],
  about: {
    paragraphs: [
      '你好，我是「你的名字」，一名热爱技术与产品的软件开发工程师。我关注的不只是代码能否运行，更在意它是否易维护、可扩展，以及能否为使用者创造真实价值。',
      '在过往的项目中，我参与过从需求分析、架构设计到上线运维的完整流程，习惯用工程化思维解决问题，也乐于与不同角色协作，把复杂的事情做简单。',
    ],
    highlights: [
      {
        title: '工程化思维',
        description: '重视代码质量、测试与可维护性，让系统经得起持续迭代。',
      },
      {
        title: '快速学习',
        description: '面对新技术与陌生领域，能够快速建立知识框架并落地实践。',
      },
      {
        title: '结果导向',
        description: '从业务目标出发，持续打磨细节，确保交付真正有效。',
      },
    ],
    facts: [
      { label: '所在城市', value: '中国 · 可远程' },
      { label: '求职方向', value: '后端 / 全栈开发' },
      { label: '当前状态', value: '开放新的工作机会' },
      { label: '常用邮箱', value: 'you@example.com' },
    ],
  },
  skills: [
    {
      icon: 'server',
      title: '后端开发',
      description: '构建稳定、可扩展的服务端应用与接口。',
      items: ['Java', 'Spring Boot', 'Spring Cloud', 'MyBatis', 'RESTful API', 'Microservices'],
    },
    {
      icon: 'layout',
      title: '前端开发',
      description: '还原设计稿，打造流畅自然的交互体验。',
      items: ['Vue 3', 'TypeScript', 'Pinia', 'Tailwind CSS', 'Vite', 'Element Plus'],
    },
    {
      icon: 'database',
      title: '数据与中间件',
      description: '数据建模、缓存与消息队列的合理运用。',
      items: ['MySQL', 'Redis', 'RabbitMQ', 'Elasticsearch', 'MongoDB'],
    },
    {
      icon: 'tools',
      title: '工程与运维',
      description: '让开发、测试、上线流程更高效可靠。',
      items: ['Git', 'Docker', 'Linux', 'Nginx', 'CI/CD', 'Jenkins'],
    },
  ],
  projects: [
    {
      index: '01',
      title: '项目名称 A',
      subtitle: '企业级任务调度与管理平台',
      description:
        '面向内部团队的分布式任务调度平台，支持任务编排、实时监控与失败重试，帮助团队把重复性工作自动化。',
      highlights: [
        '设计任务分片与失败重试机制，提升任务执行可靠性',
        '基于 WebSocket 实现任务状态实时推送',
        '通过缓存与异步化优化核心接口响应速度',
      ],
      tech: ['Java', 'Spring Boot', 'MySQL', 'Redis', 'WebSocket', 'Docker'],
      links: [
        { label: '查看源码', url: 'https://github.com/Treper666', type: 'code' },
      ],
      tone: 'cyan',
      featured: true,
    },
    {
      index: '02',
      title: '项目名称 B',
      subtitle: '个人作品集与内容展示站',
      description:
        '使用现代前端技术栈打造的个人展示站点，具备入场动画、响应式布局与流畅的滚动交互，兼顾视觉表现与访问性能。',
      highlights: [
        '自定义入场动画与滚动显现节奏',
        '移动端优先的响应式布局',
        '零外部字体依赖，首屏加载迅速',
      ],
      tech: ['Vue 3', 'TypeScript', 'Vite', 'Tailwind CSS'],
      links: [{ label: '查看源码', url: 'https://github.com/Treper666/MySelf', type: 'code' }],
      tone: 'violet',
    },
    {
      index: '03',
      title: '项目名称 C',
      subtitle: '数据分析与可视化后台',
      description:
        '将复杂业务数据聚合为清晰的图表与指标面板，帮助运营与管理层快速掌握关键趋势并做出决策。',
      highlights: ['多维度指标聚合与筛选', '图表按需加载，优化首屏性能', '基于权限的数据访问控制'],
      tech: ['Java', 'Spring Boot', 'MySQL', 'Vue 3', 'ECharts'],
      links: [{ label: '查看源码', url: 'https://github.com/Treper666', type: 'code' }],
      tone: 'emerald',
    },
  ],
  timeline: [
    {
      period: '2024 — 至今',
      title: '软件开发工程师',
      org: '某科技有限公司（示例）',
      description: '负责核心业务系统的后端设计与开发，参与架构演进与性能优化，并推动团队工程规范落地。',
      tags: ['Java', 'Spring Boot', '微服务', '团队协作'],
    },
    {
      period: '2022 — 2024',
      title: '后端开发工程师',
      org: '某互联网公司（示例）',
      description: '参与多个业务模块的设计与迭代，负责接口性能优化与线上问题排查，积累了完整的项目交付经验。',
      tags: ['MySQL', 'Redis', '问题排查', '性能优化'],
    },
    {
      period: '2018 — 2022',
      title: '计算机科学与技术 · 本科',
      org: '某大学（示例）',
      description: '系统学习计算机基础与软件工程知识，参与多项课程实践与竞赛项目，培养了扎实的编程习惯。',
      tags: ['计算机基础', '数据结构', '算法', '软件工程'],
    },
  ],
  codeStack: ['Java', 'Vue', 'TypeScript'],
  codeNote: '// 保持好奇，持续构建',
}
<script setup lang="ts">
import { ref } from 'vue'
import { Plus, X } from '@lucide/vue'

const props = withDefaults(
  defineProps<{
    modelValue: string[]
    placeholder?: string
  }>(),
  { placeholder: '输入后按回车添加' },
)

const emit = defineEmits<{
  'update:modelValue': [value: string[]]
}>()

const input = ref('')
const inputRef = ref<HTMLInputElement | null>(null)

function focusInput() {
  inputRef.value?.focus()
}

function add() {
  const value = input.value.trim()
  if (!value) return
  if (!props.modelValue.includes(value)) {
    emit('update:modelValue', [...props.modelValue, value])
  }
  input.value = ''
}

function remove(index: number) {
  emit('update:modelValue', props.modelValue.filter((_, itemIndex) => itemIndex !== index))
}

function handleKeydown(event: KeyboardEvent) {
  if (event.key === 'Enter' || event.key === ',') {
    event.preventDefault()
    add()
  } else if (event.key === 'Backspace' && !input.value && props.modelValue.length) {
    remove(props.modelValue.length - 1)
  }
}
</script>

<template>
  <div class="tag-input" @click="focusInput">
    <span v-for="(tag, index) in modelValue" :key="`${tag}-${index}`" class="tag-chip">
      {{ tag }}
      <button type="button" aria-label="移除标签" @click.stop="remove(index)">
        <X :size="12" />
      </button>
    </span>
    <input
      ref="inputRef"
      v-model="input"
      :placeholder="placeholder"
      @keydown="handleKeydown"
      @blur="add"
    />
    <button type="button" class="tag-add-btn" aria-label="添加标签" @click.stop="add">
      <Plus :size="14" />
    </button>
  </div>
</template>

<style scoped>
.tag-input {
  display: flex;
  min-height: 2.85rem;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.4rem;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 0.75rem;
  padding: 0.4rem 0.5rem;
  background: rgba(5, 7, 15, 0.72);
  cursor: text;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.tag-input:focus-within {
  border-color: rgba(34, 211, 238, 0.5);
  box-shadow: 0 0 0 3px rgba(34, 211, 238, 0.08);
}

.tag-chip {
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  border: 1px solid rgba(34, 211, 238, 0.25);
  border-radius: 999px;
  padding: 0.22rem 0.4rem 0.22rem 0.6rem;
  background: rgba(34, 211, 238, 0.09);
  font-size: 0.78rem;
  color: #a5f3fc;
}

.tag-chip button {
  display: inline-flex;
  border: 0;
  border-radius: 999px;
  padding: 0.1rem;
  background: transparent;
  color: inherit;
  opacity: 0.65;
  cursor: pointer;
}

.tag-chip button:hover {
  background: rgba(255, 255, 255, 0.1);
  opacity: 1;
}

.tag-input input {
  min-width: 100px;
  flex: 1;
  border: 0;
  outline: 0;
  padding: 0.25rem 0.35rem;
  background: transparent;
  color: #e2e8f0;
  font: inherit;
  font-size: 0.85rem;
}

.tag-input input::placeholder {
  color: #475569;
}

.tag-add-btn {
  display: inline-flex;
  width: 1.8rem;
  height: 1.8rem;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(34, 211, 238, 0.25);
  border-radius: 0.55rem;
  background: rgba(34, 211, 238, 0.08);
  color: #67e8f9;
  cursor: pointer;
}

.tag-add-btn:hover {
  border-color: rgba(34, 211, 238, 0.5);
  background: rgba(34, 211, 238, 0.15);
}
</style>
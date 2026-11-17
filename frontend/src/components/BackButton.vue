<template>
  <button
    type="button"
    class="back-button"
    :class="`back-button--${variant}`"
    aria-label="返回上一页"
    title="返回上一页"
    @click="goBack"
  >
    <span class="back-button-arrow" aria-hidden="true">←</span>
  </button>
</template>

<script setup>
import { useRouter } from 'vue-router'

defineProps({
  variant: {
    type: String,
    default: 'light'
  }
})

const router = useRouter()

function goBack() {
  if (window.history.state?.back) {
    router.back()
    return
  }
  router.push('/')
}
</script>

<style scoped>
.back-button {
  flex: none;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  min-height: 36px;
  padding: 0;
  border: 1px solid rgba(199, 210, 254, 0.72);
  border-radius: 10px;
  appearance: none;
  background: rgba(255, 255, 255, 0.72);
  color: var(--brand-dark);
  font: inherit;
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
  cursor: pointer;
  transition: background-color 0.2s ease, border-color 0.2s ease, transform 0.2s var(--ease-out);
}

.back-button:hover {
  border-color: rgba(129, 140, 248, 0.58);
  background: #fff;
  transform: translateX(-2px);
}

.back-button:focus-visible {
  outline: 2px solid var(--brand);
  outline-offset: 2px;
}

.back-button-arrow {
  font-size: 17px;
  line-height: 1;
}

.back-button--dark {
  border-color: rgba(148, 163, 184, 0.22);
  background: rgba(148, 163, 184, 0.08);
  color: #dbe7ff;
}

.back-button--dark:hover {
  border-color: rgba(129, 140, 248, 0.46);
  background: rgba(129, 140, 248, 0.14);
}

</style>

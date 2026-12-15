<script setup lang="ts">
import { ArrowUp } from '@lucide/vue'
import { usePreferredReducedMotion, useWindowScroll } from '@vueuse/core'

const { y } = useWindowScroll()
const reduced = usePreferredReducedMotion()
const visible = computed(() => y.value > 600)

function toTop() {
  window.scrollTo({ top: 0, behavior: reduced.value === 'reduce' ? 'auto' : 'smooth' })
}
</script>

<template lang="pug">
ClientOnly
  Transition(name="back-to-top")
    Button.gradua-site-back-to-top(v-if="visible" variant="outline" size="icon-lg" aria-label="Voltar ao topo" @click="toTop")
      ArrowUp
</template>

<style>
.gradua-site-back-to-top {
  @apply fixed right-5 bottom-[max(1.25rem,env(safe-area-inset-bottom))] z-40 rounded-full bg-card/90 shadow-lg backdrop-blur;
}
.back-to-top-enter-active, .back-to-top-leave-active { @apply transition duration-200; }
.back-to-top-enter-from, .back-to-top-leave-to { @apply translate-y-2 opacity-0; }
</style>

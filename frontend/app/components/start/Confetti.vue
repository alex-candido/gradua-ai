<script setup lang="ts">
const colors = ['var(--primary)', 'var(--color-highlight)', 'var(--color-success)', 'var(--secondary)']
const pieces = Array.from({ length: 28 }, (_, i) => ({
  left: `${(i * 37) % 100}%`,
  delay: `${(i % 7) * 0.08}s`,
  duration: `${1.6 + (i % 5) * 0.25}s`,
  color: colors[i % colors.length],
  rotate: `${(i * 47) % 360}deg`,
}))
</script>

<template lang="pug">
.gradua-confetti(aria-hidden="true")
  span(v-for="(p, i) in pieces" :key="i" :style="{ left: p.left, animationDelay: p.delay, animationDuration: p.duration, background: p.color, rotate: p.rotate }")
</template>

<style>
.gradua-confetti {
  @apply pointer-events-none absolute inset-x-0 top-0 h-full overflow-hidden;
  span { @apply absolute -top-3 h-3 w-1.5 rounded-sm opacity-0; animation: gradua-confetti-fall ease-in forwards; }
}
@keyframes gradua-confetti-fall {
  0% { opacity: 1; transform: translateY(0) rotate(0); }
  100% { opacity: 0; transform: translateY(26rem) rotate(540deg); }
}
@media (prefers-reduced-motion: reduce) { .gradua-confetti { display: none; } }
</style>

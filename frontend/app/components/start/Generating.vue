<template lang="pug">
.gradua-start-generating(role="status")
  .generating-board(aria-hidden="true")
    .generating-column(v-for="c in 4" :key="c" :style="{ animationDelay: `${c * 0.12}s` }")
      span.generating-head
      span.generating-chip(v-for="n in 3" :key="n" :style="{ animationDelay: `${c * 0.12 + n * 0.15}s` }")
  p.generating-title Montando o seu plano…
  p.generating-text Calculando pré-requisitos, carga por semestre e o caminho até a formatura.
</template>

<style>
.gradua-start-generating {
  @apply flex flex-col items-center py-10 text-center;
  .generating-board { @apply flex gap-3; }
  .generating-column { @apply flex w-20 flex-col gap-2 rounded-xl bg-muted p-2 opacity-0 sm:w-28; animation: gradua-rise 0.4s ease-out forwards; }
  .generating-head { @apply h-3 w-1/2 rounded bg-border; }
  .generating-chip { @apply h-7 rounded-md border-l-4 border-primary bg-card opacity-0; animation: gradua-rise 0.35s ease-out forwards; }
  .generating-title { @apply mt-8 font-heading text-xl font-bold; }
  .generating-text { @apply mt-1 max-w-sm text-sm text-muted-foreground; }
}
@keyframes gradua-rise { from { opacity: 0; transform: translateY(8px); } to { opacity: 1; transform: none; } }
@media (prefers-reduced-motion: reduce) { .gradua-start-generating * { animation: none !important; opacity: 1 !important; } }
</style>

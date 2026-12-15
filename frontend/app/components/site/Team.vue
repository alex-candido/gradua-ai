<template lang="pug">
.gradua-site-team
  article.team-person(v-for="p in team" :key="p.name")
    span.team-avatar {{ initials(p.name) }}
    div
      h3.team-name {{ p.name }}
      p.team-course {{ p.course }}
      p.team-role {{ p.role }}
</template>

<style>
.gradua-site-team {
  @apply grid gap-4 sm:grid-cols-2 lg:grid-cols-3;
  .team-person { @apply card flex items-center gap-4 p-5; }
  .team-avatar { @apply flex size-12 shrink-0 items-center justify-center rounded-full bg-brand font-display font-bold text-white; }
  .team-name { @apply font-semibold; }
  .team-course { @apply text-xs font-semibold uppercase tracking-wide text-brand; }
  .team-role { @apply mt-1 text-sm text-muted-foreground; }
}
</style>
